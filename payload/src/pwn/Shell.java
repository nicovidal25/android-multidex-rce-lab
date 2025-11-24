package pwn;

import android.util.Log;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Date;

public class Shell {
    public Shell() {
        Log.d("WINNER", "Game Over");
        writeEvidence();
    }

    private void writeEvidence() {
        try (FileWriter writer = new FileWriter("/data/data/com.app.lab.rcelab_nowsecure/files/pwned.txt")) {
            String content = "PWNED " + new Date().toString() + "\n";
            writer.write(content);
        } catch (IOException e) {
            // Silently fail
        }
    }
}

