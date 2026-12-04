package br.com.daniel.trestelas;

import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class ThirdActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_third);
        ScreenInsets.apply(findViewById(R.id.screen));
        String name = NavigationData.safe(getIntent().getStringExtra(NavigationData.NAME));
        TextView greeting = findViewById(R.id.greeting);
        greeting.setText(getString(R.string.greeting,
                name.isEmpty() ? getString(R.string.visitor) : name));
        EditText colorInput = findViewById(R.id.color_input);

        // O resultado padrão já é RESULT_CANCELED se o usuário usar Voltar.
        findViewById(R.id.send_color).setOnClickListener(view -> {
            String color = colorInput.getText().toString().trim();
            if (color.isEmpty()) {
                colorInput.setError(getString(R.string.color_required));
                return;
            }
            Intent result = new Intent();
            result.putExtra(NavigationData.COLOR, color);
            setResult(RESULT_OK, result);
            finish();
        });
    }
}
