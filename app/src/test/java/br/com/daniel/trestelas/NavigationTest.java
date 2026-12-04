package br.com.daniel.trestelas;

import static org.junit.Assert.*;
import static org.robolectric.Shadows.shadowOf;
import android.app.Activity;
import android.content.Intent;
import android.widget.EditText;
import android.widget.TextView;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowActivity;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class NavigationTest {
    private static String text(Activity activity, int id) {
        return ((TextView) activity.findViewById(id)).getText().toString();
    }

    @Test public void secondReceivesNameAndOpensNewHomeWithCityWithoutFinishing() {
        try (ActivityController<MainActivity> first = Robolectric.buildActivity(MainActivity.class).setup()) {
            MainActivity home = first.get();
            ((EditText) home.findViewById(R.id.name_input)).setText("Daniel");
            ((TextView) home.findViewById(R.id.color_response)).setText("Cor favorita: Azul");
            home.findViewById(R.id.open_second).performClick();
            Intent secondIntent = shadowOf(home).getNextStartedActivity();
            assertEquals(SecondActivity.class.getName(), secondIntent.getComponent().getClassName());
            try (ActivityController<SecondActivity> secondController =
                    Robolectric.buildActivity(SecondActivity.class, secondIntent).setup()) {
                SecondActivity second = secondController.get();
                assertEquals("Olá, Daniel!", text(second, R.id.greeting));
                ((EditText) second.findViewById(R.id.city_input)).setText("Salvador");
                second.findViewById(R.id.send_city).performClick();
                assertFalse(second.isFinishing());
                Intent newHomeIntent = shadowOf(second).getNextStartedActivity();
                assertEquals(MainActivity.class.getName(), newHomeIntent.getComponent().getClassName());
                try (ActivityController<MainActivity> newHome =
                        Robolectric.buildActivity(MainActivity.class, newHomeIntent).setup()) {
                    assertNotSame(home, newHome.get());
                    assertEquals("Cidade: Salvador", text(newHome.get(), R.id.city_response));
                    assertEquals("Daniel", text(newHome.get(), R.id.name_input));
                    assertEquals("Cor favorita: Azul", text(newHome.get(), R.id.color_response));
                }
            }
        }
    }

    @Test public void thirdReturnsColorThroughRegisteredLauncherAndFinishes() {
        Intent homeIntent = new Intent().putExtra(NavigationData.CITY, "Recife");
        try (ActivityController<MainActivity> homeController =
                Robolectric.buildActivity(MainActivity.class, homeIntent).setup()) {
            MainActivity home = homeController.get();
            ((EditText) home.findViewById(R.id.name_input)).setText("Daniel");
            home.findViewById(R.id.open_third).performClick();
            ShadowActivity.IntentForResult request = shadowOf(home).getNextStartedActivityForResult();
            assertEquals(ThirdActivity.class.getName(), request.intent.getComponent().getClassName());
            try (ActivityController<ThirdActivity> thirdController =
                    Robolectric.buildActivity(ThirdActivity.class, request.intent).setup()) {
                ThirdActivity third = thirdController.get();
                assertEquals("Olá, Daniel!", text(third, R.id.greeting));
                ((EditText) third.findViewById(R.id.color_input)).setText("Azul");
                third.findViewById(R.id.send_color).performClick();
                assertTrue(third.isFinishing());
                assertEquals(Activity.RESULT_OK, shadowOf(third).getResultCode());
                assertTrue(home.getActivityResultRegistry().dispatchResult(request.requestCode,
                        shadowOf(third).getResultCode(), shadowOf(third).getResultIntent()));
                assertEquals("Cor favorita: Azul", text(home, R.id.color_response));
                assertEquals("Cidade: Recife", text(home, R.id.city_response));
                assertFalse(home.isFinishing());
            }
        }
    }

    @Test public void systemBackFromThirdDisplaysExactCanceledMessage() {
        try (ActivityController<MainActivity> homeController = Robolectric.buildActivity(MainActivity.class).setup()) {
            MainActivity home = homeController.get();
            home.findViewById(R.id.open_third).performClick();
            ShadowActivity.IntentForResult request = shadowOf(home).getNextStartedActivityForResult();
            try (ActivityController<ThirdActivity> thirdController =
                    Robolectric.buildActivity(ThirdActivity.class, request.intent).setup()) {
                ThirdActivity third = thirdController.get();
                third.getOnBackPressedDispatcher().onBackPressed();
                assertTrue(third.isFinishing());
                assertEquals(Activity.RESULT_CANCELED, shadowOf(third).getResultCode());
                home.getActivityResultRegistry().dispatchResult(request.requestCode,
                        shadowOf(third).getResultCode(), shadowOf(third).getResultIntent());
                assertEquals("Nenhuma cor escolhida", text(home, R.id.color_response));
                assertFalse(home.isFinishing());
            }
        }
    }

    @Test public void recreatingHomePreservesBothResponsesAndName() {
        Intent intent = new Intent().putExtra(NavigationData.CITY, "Natal")
                .putExtra(NavigationData.NAME, "Daniel");
        try (ActivityController<MainActivity> controller =
                Robolectric.buildActivity(MainActivity.class, intent).setup()) {
            MainActivity home = controller.get();
            home.findViewById(R.id.open_third).performClick();
            ShadowActivity.IntentForResult request = shadowOf(home).getNextStartedActivityForResult();
            home.getActivityResultRegistry().dispatchResult(request.requestCode, Activity.RESULT_OK,
                    new Intent().putExtra(NavigationData.COLOR, "Verde"));
            controller.recreate();
            assertEquals("Daniel", text(controller.get(), R.id.name_input));
            assertEquals("Cidade: Natal", text(controller.get(), R.id.city_response));
            assertEquals("Cor favorita: Verde", text(controller.get(), R.id.color_response));
        }
    }

    @Test public void emptyCityDoesNotNavigate() {
        try (ActivityController<SecondActivity> controller = Robolectric.buildActivity(SecondActivity.class).setup()) {
            SecondActivity second = controller.get();
            second.findViewById(R.id.send_city).performClick();
            assertNotNull(((EditText) second.findViewById(R.id.city_input)).getError());
            assertNull(shadowOf(second).getNextStartedActivity());
            assertFalse(second.isFinishing());
            assertEquals("Olá, visitante!", text(second, R.id.greeting));
        }
    }

    @Test public void emptyColorDoesNotFinish() {
        try (ActivityController<ThirdActivity> controller = Robolectric.buildActivity(ThirdActivity.class).setup()) {
            ThirdActivity third = controller.get();
            third.findViewById(R.id.send_color).performClick();
            assertNotNull(((EditText) third.findViewById(R.id.color_input)).getError());
            assertFalse(third.isFinishing());
        }
    }

    @Test public void missingResultDataDoesNotCrashHome() {
        try (ActivityController<MainActivity> controller = Robolectric.buildActivity(MainActivity.class).setup()) {
            MainActivity home = controller.get();
            home.findViewById(R.id.open_third).performClick();
            ShadowActivity.IntentForResult request = shadowOf(home).getNextStartedActivityForResult();
            home.getActivityResultRegistry().dispatchResult(request.requestCode, Activity.RESULT_OK, null);
            assertEquals("Nenhuma cor escolhida", text(home, R.id.color_response));
        }
    }
}
