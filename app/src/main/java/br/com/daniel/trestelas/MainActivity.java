package br.com.daniel.trestelas;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.TextView;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {
    private EditText nameInput;
    private TextView cityResponse;
    private TextView colorResponse;

    // Declarado como campo: registrado em toda criação da Activity, antes de onCreate.
    private final ActivityResultLauncher<Intent> thirdLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == Activity.RESULT_OK) {
                    Intent data = result.getData();
                    String color = data == null ? "" : NavigationData.safe(
                            data.getStringExtra(NavigationData.COLOR)).trim();
                    colorResponse.setText(color.isEmpty()
                            ? getString(R.string.no_color)
                            : getString(R.string.color_response, color));
                } else if (result.getResultCode() == Activity.RESULT_CANCELED) {
                    colorResponse.setText(R.string.no_color);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        ScreenInsets.apply(findViewById(R.id.screen));
        nameInput = findViewById(R.id.name_input);
        cityResponse = findViewById(R.id.city_response);
        colorResponse = findViewById(R.id.color_response);

        if (savedInstanceState == null) {
            // A Second envia os dados a uma NOVA instância da Home via Intent.
            Intent intent = getIntent();
            nameInput.setText(NavigationData.safe(intent.getStringExtra(NavigationData.NAME)));
            String city = intent.getStringExtra(NavigationData.CITY);
            if (city != null) cityResponse.setText(getString(R.string.city_response, city));
            String previousColor = intent.getStringExtra(NavigationData.COLOR_RESPONSE);
            if (previousColor != null) colorResponse.setText(previousColor);
        } else {
            cityResponse.setText(savedInstanceState.getString("cityResponse"));
            colorResponse.setText(savedInstanceState.getString("colorResponse"));
        }

        findViewById(R.id.open_second).setOnClickListener(view -> {
            Intent intent = new Intent(this, SecondActivity.class);
            intent.putExtra(NavigationData.NAME, nameInput.getText().toString().trim());
            // Preserva também a resposta da Third quando a Second criar outra Home.
            intent.putExtra(NavigationData.COLOR_RESPONSE, colorResponse.getText().toString());
            startActivity(intent);
        });
        findViewById(R.id.open_third).setOnClickListener(view -> {
            Intent intent = new Intent(this, ThirdActivity.class);
            intent.putExtra(NavigationData.NAME, nameInput.getText().toString().trim());
            thirdLauncher.launch(intent);
        });
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        outState.putString("cityResponse", cityResponse.getText().toString());
        outState.putString("colorResponse", colorResponse.getText().toString());
        super.onSaveInstanceState(outState);
    }
}
