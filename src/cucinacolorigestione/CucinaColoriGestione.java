package cucinacolorigestione;

import device.utils.CustomLogger;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.stage.Stage;
import metodiFX.class_template.ControllerTemplate;
import metodiFX.login.gui.Login;
import metodiFX.login.singleton.UserSing;
import my.metodi.MachineConfig;
import my.metodi.Metodi;
import my.metodi.SwitchDB;
import network.NetLogger;
import silos.CaricaDati;
import sing.*;

import javax.swing.*;

/**
 * @author t.bernasconi
 */
public class CucinaColoriGestione extends Application
{
	public static void main(String[] args)
	{
		//TODO: modificare database
		SwitchDB.getIstance().setDbTifas("tifas");
		SwitchDB.getIstance().setDbLab("laboratorio");
		//SwitchDB.getIstance().setDbTifas("test-tifas");
		//SwitchDB.getIstance().setDbLab("test-lab");
		
		//CARICAMENTO DATI (QTA) PRODOTTI SILOS
		if (args != null && args.length > 0) //path del db: solo path della cartella in cui c'è il db, non il file del db
		{
			String db_path = "";
			
			/*
			for (int i = 0; i < args.length; i += 2)
				if (args[i].equals("-dbPath"))
					db_path = args[i + 1];
			
			if (db_path.isEmpty())
				System.exit(1);
			*/
			db_path = "C:\\Users\\t.bernasconi\\Ti.F.A.S. Spa Dropbox\\Enrico Carrer\\edp\\Netbeans Project GitHub\\CucinaColori";
			
			CaricaDati cd = new CaricaDati(db_path);
			
			cd.run();
			
			System.exit(0);
		}
		
		launch(args);
	}
	
	@Override
	public void start(Stage primaryStage)
	{
		UserSing.getInstance(true, "TrackerView");
		
		if (SwitchDB.getIstance().getDbTifas().startsWith("test"))
		{
			String psw = JOptionPane.showInputDialog(null,
					"Inserisci la password",
					"Database di test",
					JOptionPane.QUESTION_MESSAGE);
			
			if (psw == null || !psw.equals("bamba"))
				System.exit(0);
		}
		
		initDati();
		doLogin();
	}
	
	private void initDati()
	{
		FornitoreSing.getInstance(true);
		MachineConfig.getInstance(new Metodi().getNomePC().toUpperCase(), SwitchDB.getIstance().getDbTifas(), "CucinaColoriGestione");
		CustomLogger.getInstance("CucinaColoriGestione");
		FR_Sing.getInstance(true);
		SingADR.getInstance(true);
		ListaProdottiSing.getInstance();
		ProdottiUsoCCSing.getInstance(true);
		NetLogger.getInstance("CucinaColori", new Metodi().getNomePC().toUpperCase());
	}
	
	private void doLogin()
	{
		ControllerTemplate controllerTemplate = new ControllerTemplate();
		
		controllerTemplate.setFxmlLocation(new FXMLLoader(CucinaColoriGestione.class.getResource("MainGui.fxml")));
		controllerTemplate.setFormTitle("Cucina Colori Gestione - v. 3.4.4");
		
		Login login = new Login();
		
		login.doLogin(controllerTemplate, "CucinaColori");
	}
}