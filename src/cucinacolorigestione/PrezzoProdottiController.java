package cucinacolorigestione;

import java.net.URL;
import java.sql.SQLException;
import java.text.ParseException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.ResourceBundle;
import java.util.TreeMap;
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
import my.metodi.SwitchDB;
import sing.FornitoreSing;

public class PrezzoProdottiController implements Initializable
{
    private String codice_prodotto = "";
    private String fornitore = "";
    private String dbTifas = SwitchDB.getIstance().getDbTifas();
    private DateFunction dateFunction = DateFunction.getInstance();
    private DialogCreator dialogCreator = DialogCreator.getInstance();
    
    @FXML
    private DatePicker jdc_data;
    @FXML
    private TextField jtf_prezzo;
    @FXML
    private Button jb_inserisci;
    
    @Override
    public void initialize(URL url, ResourceBundle rb) { }        

    public void initView(String codice_prodotto, String fornitore)
    {
	this.codice_prodotto = codice_prodotto;
	this.fornitore = FornitoreSing.getInstance().getFornitoreByNome(fornitore).getCodice();
    }
    
    private void inserisciPrezzo(String data, double prezzo)
    {
	try
	{
	    ConnessionePG_1 con = new ConnessionePG_1(dbTifas);
	    
	    String sql_delete = "DELETE FROM archivio_prezzi "
		    + "WHERE codice = '" + codice_prodotto + "' "
		    + "AND codice_fornitore = '" + fornitore + "' "
		    + "AND data = '" + data + "'";
	    
	    con.update(sql_delete);
	    
	    ArrayList<TreeMap<String, String>> al_row = new ArrayList<>();
	    TreeMap<String, String> tm_row = new TreeMap<>();
	    
	    tm_row.put("codice", codice_prodotto);
	    tm_row.put("prezzo", Double.toString(prezzo));	  
	    tm_row.put("data", data);
	    tm_row.put("codice_fornitore", fornitore);
	    al_row.add(tm_row);
	    
	    con.insertAl(al_row, "archivio_prezzi");
	    con.close();
	    
	    Stage stage = (Stage)jb_inserisci.getScene().getWindow();
	    
	    stage.close();
	}
	catch (SQLException | ParseException ex)
	{
	    ex.printStackTrace();
	    dialogCreator.showAlertDialog("Errore", 
		    "Si è verificato un errore durante l'inserimento del prezzo", 
		    "", Alert.AlertType.ERROR);
	}
    }
    
    @FXML
    private void inserisciBtnClick(MouseEvent event)
    {
	String s_prezzo = jtf_prezzo.getText().trim();
	LocalDate d_prezzo = jdc_data.getValue();
	
	if (d_prezzo == null)
	{
	    dialogCreator.showAlertDialog("Attenzione", 
		    "Data del prezzo mancante", 
		    "", Alert.AlertType.WARNING);
	    
	    return;
	}
	
	if (s_prezzo == null || s_prezzo.isEmpty())
	{
	    dialogCreator.showAlertDialog("Attenzione", 
		    "Prezzo mancante", 
		    "", Alert.AlertType.WARNING);
	    
	    return;
	}
	
	s_prezzo = s_prezzo.replace(",", ".");
	
	double prezzo = 0d;
	
	try
	{
	    prezzo = Double.parseDouble(s_prezzo);
	    
	    if (prezzo <= 0)
	    {
		dialogCreator.showAlertDialog("Attenzione", 
			"Il prezzo deve essere un numero maggiore di zero", 
			"", Alert.AlertType.WARNING);

		return;
	    }
	}
	catch (NumberFormatException ex)
	{
	    dialogCreator.showAlertDialog("Attenzione", 
		    "Il prezzo deve essere un numero maggiore di zero", 
		    "", Alert.AlertType.WARNING);
	    
	    return;
	}
	
	inserisciPrezzo(dateFunction.localDate2String(d_prezzo, "yyyy-MM-dd"), prezzo);
    }
}