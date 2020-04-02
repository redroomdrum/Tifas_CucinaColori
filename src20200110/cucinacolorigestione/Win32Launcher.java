package cucinacolorigestione;

import java.io.File;
import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;    

public class Win32Launcher  {

	
	public static final String COMMAND_PROMPT = "cmd.exe";

	public static final String ARG_COMMAND = "/C";

    public Win32Launcher(File f)  {
        try {
            launch(f);
        } catch (IOException ex) {
            System.out.println(ex.getMessage());
        }
    }
	public void launch(File f) throws IOException  {
            // Preparo comando
            String[] command = new String[3];
            command[0] = COMMAND_PROMPT;
            command[1] = ARG_COMMAND;
            command[2] = "\"" + f.getAbsolutePath().replaceAll("\\\\", "/") + "\"";
            // Lancio comando
            Runtime.getRuntime().exec(command);
	}
}
