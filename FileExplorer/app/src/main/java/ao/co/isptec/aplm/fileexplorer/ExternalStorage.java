package ao.co.isptec.aplm.fileexplorer;



import android.app.Activity;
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

import java.io.File;
import java.nio.channels.AsynchronousChannelGroup;

public class ExternalStorage extends Activity implements Handler.Callback{

    // wrap some operations that are likely to be needed in more than one place in FileUtil

    private EditText input;
    private TextView output;
    private Button write;
    private Button read;

    private Handler handler;

    @Override
    public void onCreate(final Bundle icicle) {
        super.onCreate(icicle);
        this.setContentView(R.layout.activity_external_storage);

        this.input = (EditText) findViewById(R.id.external_storage_input);
        this.output = (TextView) findViewById(R.id.external_storage_output);

        this.write = (Button) findViewById(R.id.external_storage_write_button);
        this.write.setOnClickListener(new OnClickListener() {
            public void onClick(final View v) {
               new WriteTask().execute(input.getText().toString());
            }
        });

        this.read = (Button) findViewById(R.id.external_storage_read_button);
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
            if (!FileUtil.isExternalStorageWritable()) {
                return false;
            }
            File dir = getExternalFilesDir(null);
            if (dir == null) {
                return false;
            }
            File file = new File(dir, "test.txt");
            try {
                FileUtil.writeStringAsFile(params[0], file);
                sendMessage("File written");
                return true;
            } catch (Exception e) {
                sendMessage("External storage not writable");
                return false;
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



    private class ReadTask extends AsyncTask<Void, Void, String>{
        protected String doInBackground(Void... params){
            if (FileUtil.isExternalStorageReadable()) {
                File dir = getExternalFilesDir(null);
                File file = new File(dir, "test.txt");
                if (file.exists() && file.canRead()) {
                    sendMessage("File read");
                    return FileUtil.readFileAsString(file);
                } else {
                    sendMessage("Unable to read file: " + file.getAbsolutePath());
                }
            } else {
                sendMessage("External storage not readable");
            }
            return null;
        }

        protected void onPostExecute(String texto){
            if(texto != null)
                output.setText(texto);
        }
    }

}
