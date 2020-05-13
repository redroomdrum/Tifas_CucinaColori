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
import my.metodi.ConnessionePG_1;
import my.metodi.QueryFilter;
import my.metodi.SwitchDB;

import java.net.URL;
import java.sql.SQLException;
import java.text.ParseException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.ResourceBundle;
import java.util.TreeMap;

public class MSDS_SetiDatiController implements Initializable
{
	private String dbTifas = SwitchDB.getIstance().getDbTifas();
	private String codice_prodotto = "";
	private String codice_fornitore = "";
	private DialogCreator dialogCreator = DialogCreator.getInstance();
	private DateFunction dateFunction = DateFunction.getInstance();
	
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
			dialogCreator.showAlertDialog("Attenzio",
					"Data delle versione della scheda di sicurezza mancante",
					"", Alert.AlertType.WARNING);
			
			return;
		}
		
		if (s_versione.isEmpty())
			s_versione = null;
		
		ArrayList<TreeMap<String, String>> al_row = new ArrayList<>();
		TreeMap<String, String> tm_row = new TreeMap<>();
		
		tm_row.put("msds_versione", s_versione);
		tm_row.put("msds_data", dateFunction.localDate2String(d_versione, "yyyy-MM-dd"));
		al_row.add(tm_row);
		
		ArrayList<QueryFilter> al_filter = new ArrayList<>();
		QueryFilter qf_prodotto = new QueryFilter();
		
		qf_prodotto.setNomeCampo("codice_prodotto");
		qf_prodotto.setTipoConfronto("=");
		qf_prodotto.setValore(codice_prodotto);
		
		al_filter.add(qf_prodotto);
		
		QueryFilter qf_fornitore = new QueryFilter();
		qf_fornitore.setNomeCampo("codice_fornitore");
		qf_fornitore.setTipoConfronto("=");
		qf_fornitore.setValore(codice_fornitore);
		
		al_filter.add(qf_fornitore);
		
		try
		{
			ConnessionePG_1 con = new ConnessionePG_1(dbTifas);
			
			con.updateAl(al_row, al_filter, "archivio_prodotti2fornitore");
			con.close();
			
			Stage stage = (Stage) jb_inserisci.getScene().getWindow();
			
			stage.close();
		}
		catch (SQLException | ParseException ex)
		{
			ex.printStackTrace();
			CustomLogger.getInstance("CucinaColoriGestione").addSQLExceptionLog((SQLException) ex,"");
			dialogCreator.showAlertDialog("Errore",
					"Si è verificato un errore durante l'inserimento dei dati della scheda di sicurezza",
					"", Alert.AlertType.ERROR);
		}
	}
}