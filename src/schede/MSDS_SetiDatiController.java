package schede;

import device.utils.CustomLogger;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;
import metodiFX.utils.DateFunction;
import metodiFX.utils.DialogCreator;
import my.metodi.ConnessionePG;
import my.metodi.SwitchDB;

import java.net.URL;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ResourceBundle;

public class MSDS_SetiDatiController implements Initializable
{
	private final String dbTifas = SwitchDB.getIstance().getDbTifas();
	private final DialogCreator dialogCreator = DialogCreator.getInstance();
	private final DateFunction dateFunction = DateFunction.getInstance();
	private String codice_prodotto = "";
	private String codice_fornitore = "";
	
	@FXML
	private DatePicker jdc_data;
	@FXML
	private TextField jtf_versione;
	@FXML
	private Button jb_inserisci;
	
	@Override
	public void initialize(URL url, ResourceBundle rb) { }
	
	public void initView(String codice_prodotto, String codice_fornitore)
	{
		this.codice_prodotto = codice_prodotto;
		this.codice_fornitore = codice_fornitore;
	}
	
	@FXML
	private void inserisciBtnClick(MouseEvent event)
	{
		String s_versione = jtf_versione.getText().trim();
		LocalDate d_versione = jdc_data.getValue();
		
		if (d_versione == null)
		{
			dialogCreator.showAlertDialog("Attenzione",
					"Data delle versione della scheda di sicurezza mancante",
					"", Alert.AlertType.WARNING);
			
			return;
		}
		
		if (s_versione.isEmpty())
			s_versione = null;
		else
			s_versione = "'" + s_versione + "'";
		
		try
		{
			ConnessionePG con = new ConnessionePG(dbTifas);
			String sql_update = "UPDATE archivio_prodotti2fornitore " +
					"SET msds_versione = " + s_versione + ", msds_data = '" + dateFunction.localDate2String(d_versione, "yyyy-MM-dd") + "' " +
					"WHERE codice_prodotto = '" + codice_prodotto + "' " +
					"AND codice_fornitore = '" + codice_fornitore + "'";
			
			con.update(sql_update);
			con.close();
			
			Stage stage = (Stage) jb_inserisci.getScene().getWindow();
			
			stage.close();
		}
		catch (SQLException ex)
		{
			ex.printStackTrace();
			CustomLogger.getInstance("CucinaColoriGestione").addLogString("Errore nel metodo inserisciBtnClick in MSDS_SetDatiController");
			CustomLogger.getInstance("CucinaColoriGestione").addSQLExceptionLog(ex,"");
			dialogCreator.showAlertDialog("Errore",
					"Si è verificato un errore durante l'aggiornamento dei dati della scheda di sicurezza",
					"", Alert.AlertType.ERROR);
		}
	}
}