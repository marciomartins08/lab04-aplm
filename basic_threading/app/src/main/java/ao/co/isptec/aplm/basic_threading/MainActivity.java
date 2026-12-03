package ao.co.isptec.aplm.basic_threading;

import android.os.Bundle;
import android.util.Log;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {
    Button btnStart;
    Button btnStop;
    Thread t;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        btnStart = findViewById(R.id.buttonStart);
        btnStop = findViewById(R.id.buttonStop);

        btnStart.setOnClickListener(v -> {
            Runnable runnable = new Runnable() {
                @Override
                public void run() {
                    int count = 0;

                    while (!Thread.currentThread().isInterrupted()) {
                        try {
                            Thread.sleep(1000);
                            count++;
                            Log.d("TimerThread", "Contador: " + count);

                        } catch (InterruptedException e) {
                            break;
                        }
                    }
                }
            };
            t = new Thread(runnable);
            t.start();
        });

        btnStop.setOnClickListener(v -> {
            if (t != null) {
                t.interrupt();
            }
        });
    }
}