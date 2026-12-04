package br.com.daniel.trestelas;

import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class SecondActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_second);
        ScreenInsets.apply(findViewById(R.id.screen));
        String name = NavigationData.safe(getIntent().getStringExtra(NavigationData.NAME));
        TextView greeting = findViewById(R.id.greeting);
        greeting.setText(getString(R.string.greeting,
                name.isEmpty() ? getString(R.string.visitor) : name));
        EditText cityInput = findViewById(R.id.city_input);

        findViewById(R.id.send_city).setOnClickListener(view -> {
            String city = cityInput.getText().toString().trim();
            if (city.isEmpty()) {
                cityInput.setError(getString(R.string.city_required));
                return;
            }
            Intent home = new Intent(this, MainActivity.class);
            home.putExtra(NavigationData.CITY, city);
            home.putExtra(NavigationData.NAME, name);
            home.putExtra(NavigationData.COLOR_RESPONSE,
                    getIntent().getStringExtra(NavigationData.COLOR_RESPONSE));
            // Sem resultado e sem encerrar a Second: cria outra Home na pilha.
            startActivity(home);
        });
    }
}
