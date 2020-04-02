package cucinacolorigestione;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;


public class Propriety {
    private static String s_machine="";
    
    public Propriety() {
        run();
    }
    
    public static void readCfgFile(String path) throws IOException {
        Properties properties = new Properties();
        File file=new File(path);
        properties.load(new FileInputStream(file));
        s_machine = properties.getProperty("machine_name");
    }
    
    public String getName(){
        return s_machine;
    }
    
    public  void run() {
      try{
        readCfgFile("../inf/config.inf");
        System.out.println("machine: "+s_machine);
        
      }catch(IOException e){
            try {
                readCfgFile("inf/config.inf");
            } catch (IOException ex) {
                Logger.getLogger(Propriety.class.getName()).log(Level.SEVERE, null, ex);
            }
        System.out.println("machine: "+s_machine);
      }
    }
}