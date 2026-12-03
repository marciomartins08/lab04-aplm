package ao.co.isptec.aplm.fileexplorer;



import android.app.Activity;
import android.content.Context;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.util.Log;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Scanner;

public class InternalStorage extends Activity implements Handler.Callback {

    private static final String LINE_SEP = System.getProperty("line.separator");

    private EditText input;
    private TextView output;
    private Button write;
    private Button read;

    private Handler handler;

    @Override
    public void onCreate(final Bundle icicle) {
        super.onCreate(icicle);
        this.setContentView(R.layout.activity_internal_storage);

        this.input = (EditText) findViewById(R.id.internal_storage_input);
        this.output = (TextView) findViewById(R.id.internal_storage_output);

        this.write = (Button) findViewById(R.id.internal_storage_write_button);
        this.write.setOnClickListener(new OnClickListener() {
            public void onClick(final View v) {
                new WriteTask().execute(input.getText().toString());
            }
        });

        this.read = (Button) findViewById(R.id.internal_storage_read_button);
        this.read.setOnClickListener(new OnClickListener() {
            public void onClick(final View v) {
                new ReadTask().execute();
            }
        });

        handler = new Handler((Handler.Callback) this);
    }
    private void sendMessage(String texto){
        Bundle bundle = new Bundle();
        bundle.putString("text", texto);
        Message msg = new Message();
        msg.setData(bundle);
        handler.sendMessage(msg);
    }
    @Override
    public boolean handleMessage(@NonNull Message msg){
        String texto = msg.getData().getString("text");
        Toast.makeText(this, texto, Toast.LENGTH_SHORT).show();
        return true;
    }


    private class WriteTask extends AsyncTask<String, Void, Boolean> {

        @Override
        protected Boolean doInBackground(String... params) {
            FileOutputStream fos = null;
            try {
                fos = openFileOutput("test.txt", Context.MODE_PRIVATE);
                fos.write(params[0].getBytes("UTF-8"));
                sendMessage("File written");
                return true;
            } catch (IOException e) {
                sendMessage("Write failed");
                return false;
            } finally {
                if (fos != null) {
                    try { fos.close(); }
                    catch (IOException e) { Log.d(Constants.LOG_TAG, "Close error"); }
                }
            }
        }

        @Override
        protected void onPostExecute(Boolean ehValido) {
            if (ehValido) {
                input.setText("");
                output.setText("");
            }
        }
    }

    private class ReadTask extends  AsyncTask<Void, Void, String> {

        @Override
        protected String doInBackground(Void... params) {
            FileInputStream fis = null;
            Scanner scanner = null;
            StringBuilder sb = new StringBuilder();
            try {
                fis = openFileInput("test.txt");
                // scanner does mean one more object, but it's easier to work with
                scanner = new Scanner(fis);
                while (scanner.hasNextLine()) {
                    sb.append(scanner.nextLine() + LINE_SEP);
                }
                sendMessage("File read");
            } catch (FileNotFoundException e) {
                Log.e(Constants.LOG_TAG, "File not found", e);
            } finally {
                if (fis != null) {
                    try {
                        fis.close();
                    } catch (IOException e) {
                        Log.d("FileExplorer", "Close error.");
                    }
                }
                if (scanner != null) {
                    scanner.close();
                }
            }
            return sb.toString();
        }

        @Override
        protected void onPostExecute(String texto){
            output.setText(texto);
        }
    }

}