package ordine;

import sing.ControlloDDTSing;
import jfx_table_row.ControlloDDTListTRow;
import java.net.URL;
import java.time.LocalDate;
import java.util.ResourceBundle;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;
import metodiFX.utils.DateFunction;
import metodiFX.utils.DialogCreator;

public class ControlloDDTEditController implements Initializable
{
    private DialogCreator dialogCreator = DialogCreator.getInstance();
    private DateFunction dateFunction = DateFunction.getInstance();
    private ControlloDDTSing controlloDDTSing = ControlloDDTSing.getInstance(false);
    private ControlloDDTListTRow dataView = null;
    
    @FXML
    private Label jl_fornitore;
    @FXML
    private TextField jtf_ddt_numero;
    @FXML
    private DatePicker jdc_ddt_data;
    @FXML
    private DatePicker jdc_data_arrivo;
    @FXML
    private Button jb_conferma;
    @FXML
    private Button jb_annulla;
    
    @Override
    public void initialize(URL url, ResourceBundle rb)
    {
    }
    
    public void initView(ControlloDDTListTRow data)
    {
	dataView = data;
	setGui();
    }
    
    private void setGui()
    {
	jl_fornitore.setText("Fornitore: " + dataView.getFornitore());
	jtf_ddt_numero.setText(dataView.getNumeroDDT());
	jdc_ddt_data.setValue(dateFunction.string2LocalDate(dataView.getDataDDT()));
	jdc_data_arrivo.setValue(dateFunction.string2LocalDate(dataView.getDataArrivo()));
    }

    @FXML
    private void confermaBtnClick(MouseEvent event)
    {
	String new_ddt_num = jtf_ddt_numero.getText().trim();
	LocalDate new_ddt_data = jdc_ddt_data.getValue();
	LocalDate new_data_arrivo = jdc_data_arrivo.getValue();
	
	if (new_ddt_num.isEmpty() || new_ddt_data == null || new_data_arrivo == null)
	{
	    dialogCreator.showAlertDialog("Attenzione", 
		    "Campi mancanti", 
		    "Alcuni campi non sono stati compilati", 
		    Alert.AlertType.WARNING);
	    
	    return;
	}
	
	if (!controlloDDTSing.updateDatiDDT(dataView.getIdDDT(), new_ddt_num, 
		dateFunction.localDate2String(new_ddt_data, "yyyy-MM-dd"), 
		dateFunction.localDate2String(new_data_arrivo, "yyyy-MM-dd")))
	{
	    dialogCreator.showAlertDialog("Errore", 
		    "Errore aggiornamento dati DDT", 
		    "Si è verificato un errore durante l'aggiornamento dei dati del DDT selezionato", 
		    Alert.AlertType.ERROR);
	    
	    return;
	}
	
	Stage stage = (Stage)jb_conferma.getScene().getWindow();
	
	stage.close();
    }

    @FXML
    private void annullaBtnClick(MouseEvent event)
    {
	Stage stage = (Stage)jb_annulla.getScene().getWindow();
	
	stage.close();
    }
}