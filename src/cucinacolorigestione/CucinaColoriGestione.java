package cucinacolorigestione;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Alert;
import javafx.stage.Stage;
import metodiFX.class_template.ControllerTemplate;
import metodiFX.login.gui.Login;
import metodiFX.login.singleton.UserSing;
import my.metodi.ConnessionePG;
import my.metodi.MachineConfig;
import my.metodi.Metodi;
import my.metodi.SwitchDB;
import my.utils.DialogCreator;
import silos.CaricaDati;
import sing.FR_Sing;
import sing.FornitoreSing;
import sing.ListaProdottiSing;
import sing.SingADR;

import javax.swing.*;
import java.sql.SQLException;
import java.util.Hashtable;
import java.util.Vector;

/**
 * @author t.bernasconi
 */
public class CucinaColoriGestione extends Application
{
	public static void main(String[] args)
	{
		SwitchDB.getIstance().setDbTifas("test-tifas");
		MachineConfig mc = MachineConfig.getInstance(new Metodi().getNomePC().toUpperCase(), SwitchDB.getIstance().getDbTifas(), "CucinaColoriGestione");
		
		if (args.length > 0)
		{
			String db_path = "";
			String db_reader = "";
			String out = mc.getProgramFolder("temp", "CucinaColoriGestione");
			
			for (int i = 0; i < args.length; i += 2)
			{
				if (args[i].equals("-dbPath"))
					db_path = args[i + 1];
				else if (args[i].equals("-dbReader"))
					db_reader = args[i + 1];
			}
			
			CaricaDati cd = new CaricaDati(db_path, db_reader, out);
			
			cd.run();
			
			System.exit(0);
		}
		
		launch(args);
	}
	
	@Override
	public void start(Stage primaryStage)
	{
		try
		{
			SwitchDB.getIstance().setDbTifas("test-tifas");
			UserSing userSing = UserSing.getInstance(true, "TrackerView");
			
			if (SwitchDB.getIstance().getDbTifas().startsWith("test"))
			{
				String psw = JOptionPane.showInputDialog(null,
						"Inserisci la password",
						"Database di test",
						JOptionPane.QUESTION_MESSAGE);
				
				if (psw == null || !psw.equals("bamba"))
					System.exit(0);
			}
			
			FornitoreSing.getInstance();
			MachineConfig.getInstance(new Metodi().getNomePC().toUpperCase(), SwitchDB.getIstance().getDbTifas(), "CucinaColoriGestione");
			FR_Sing sing = FR_Sing.getInstance();
			SingADR.getInstance(true);
			String dbTifas = SwitchDB.getIstance().getDbTifas();
			ConnessionePG con = new ConnessionePG(dbTifas);
			String sql = "SELECT stato "
					+ "FROM stato_programmi "
					+ " WHERE nome = 'cucina colori'";
			Vector v_par = new Vector();
			v_par.add("stato");
			
			Vector v_res = con.getResult(sql, v_par);
			con.close();
			Hashtable ht = (Hashtable) v_res.get(0);
			ListaProdottiSing lp = ListaProdottiSing.getIstance();
			
			if (!((boolean) ht.get("stato").equals("t")))
			{
				DialogCreator.getInstance().showAlertDialog("Attenzioe",
						"Il programma è attualmente in manutenzione",
						"Ci scusiamo per il disagio",
						Alert.AlertType.WARNING);
				
				return;
			}
			
			ControllerTemplate controllerTemplate = new ControllerTemplate();
			
			controllerTemplate.setFxmlLocation(new FXMLLoader(CucinaColoriGestione.class.getResource("MainGui.fxml")));
			controllerTemplate.setFormTitle("Cucina Colori v 2.0");
			
			Login login = new Login();
			
			login.doLogin(controllerTemplate);
		}
		catch (SQLException e)
		{
			e.printStackTrace();
		}
	}
}
