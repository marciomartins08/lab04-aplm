package ao.co.isptec.aplm.simpleimagedownload;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URL;



public class MainActivity extends AppCompatActivity implements Handler.Callback {
    public static final String KEY_HANDLER_MSG = "status";
    private static final String IMAGE_SOURCE = "https://picsum.photos/400/300";
    private Button btnDownloadFile;
    private Button btnDownloadFileAsync;
    private TextView statusTextView;
    private ImageView imageView;
    // declare handler
    private Handler handler;
    private Runnable imageDownloader;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        btnDownloadFile = (Button) findViewById(R.id.btnDownloadFile);
        btnDownloadFileAsync = (Button) findViewById(R.id.btnDownloadFileAsync);
        imageView = (ImageView) findViewById(R.id.image_view);
        statusTextView = (TextView) findViewById(R.id.status);

        // exercise 1 - step 1
        btnDownloadFile.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                new Thread(imageDownloader, "Download thread").start();
                statusTextView.setText(getString(R.string.download_started));
            }
        });

        // exercise 1 - step 1
        imageDownloader = new Runnable() {
            public void run() {
                // exercise 1 - step 1
                downloadImage(IMAGE_SOURCE);
            }
        };

        // exercise 1 - step 2 to implement
        btnDownloadFileAsync.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                new DownloadTask().execute(IMAGE_SOURCE);
            }
        });

        // initialize handler
        handler = new Handler((Handler.Callback) this);
    }

    private void downloadImage(String urlStr){
        try {
//            URL imageUrl = new URL("https", "android.com", "/images/froyo.png");
            URL imageUrl = new URL(urlStr);
            Bitmap image = BitmapFactory.decodeStream(imageUrl.openStream());
            if (image != null) {
                sendMessage(getString(R.string.download_success));
            } else {
                sendMessage(getString(R.string.download_failed_stream));
            }
        } catch (Exception e) {
            sendMessage(getString(R.string.download_failed));
            e.printStackTrace();
        }
    }

    private void sendMessage(String what){
        Bundle bundle = new Bundle();
        bundle.putString("status", what);
        Message message = new Message();
        message.setData(bundle);
        handler.sendMessage(message);
    }

    @Override
    public boolean handleMessage(@NonNull Message msg) {
        String text = msg.getData().getString("status");
        TextView status = findViewById(R.id.status);
        status.setText(text);
        return true;
    }

    @Override
    public void onPointerCaptureChanged(boolean hasCapture) {
        super.onPointerCaptureChanged(hasCapture);
    }

    public class DownloadTask extends AsyncTask<String, Void, Bitmap>{

        @Override
        protected Bitmap doInBackground(String... urls) {
            try {
                URL imageUrl = new URL(urls[0]);
                Bitmap bitmap = BitmapFactory.decodeStream(imageUrl.openStream());
                if (bitmap != null) {
                    sendMessage(getString(R.string.download_success));
                } else {
                    sendMessage(getString(R.string.download_failed_stream));
                }
                return bitmap;
            } catch (Exception e) {
                sendMessage(getString(R.string.download_failed));
                return null;
            }
        }

        @Override
        protected void onPostExecute(Bitmap result){
            imageView.setImageBitmap(result);
        }
    }

}