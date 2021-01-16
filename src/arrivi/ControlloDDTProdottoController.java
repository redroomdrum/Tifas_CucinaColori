package arrivi;

import fornitore.beans.Fornitore;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;
import jfx_table_row.ControlloDDTSpecTRow;
import metodiFX.utils.DateFunction;
import metodiFX.utils.DialogCreator;
import my.metodi.Metodi;
import sing.ControlloDDTSing;

import java.net.URL;
import java.time.LocalDate;
import java.util.ResourceBundle;

public class ControlloDDTProdottoController implements Initializable
{
	private DialogCreator dialogCreator = DialogCreator.getInstance();
	private DateFunction dateFunction = DateFunction.getInstance();
	private ControlloDDTSing controlloDDTSing = ControlloDDTSing.getInstance(false);
	private ControlloDDTSpecTRow dataView = null;
	private Fornitore fornitore = null;
	private String id_arrivo = "";
	private Metodi metodi = new Metodi();
	
	@FXML
	private Label jl_prodotto;
	@FXML
	private Label jl_ordine;
	@FXML
	private TextField jta_qta_ordine;
	@FXML
	private TextField jtf_lotto;
	@FXML
	private TextField jtf_num_lotti;
	@FXML
	private TextField jtf_prezzo;
	@FXML
	private TextField jtf_peso_lotto;
	@FXML
	private Button jb_conferma;
	@FXML
	private Button jb_annulla;
	
	@Override
	public void initialize(URL url, ResourceBundle rb) { }
	
	public void initView(ControlloDDTSpecTRow data, Fornitore fornitore, String id_arrivo)
	{
		dataView = data;
		this.fornitore = fornitore;
		this.id_arrivo = id_arrivo;
		
		setLabel();
		setJtf();
	}
	
	private void setLabel()
	{
		jl_ordine.setText("N° ordine: " + dataView.getNumOrdine());
		jl_prodotto.setText(dataView.getCodice() + " - " + dataView.getNome());
	}
	
	private void setJtf()
	{
		jta_qta_ordine.setText(dataView.getQtaOrdine());
		jtf_lotto.setText(dataView.getLotto());
		jtf_num_lotti.setText(dataView.getNumLotti());
		jtf_prezzo.setText(dataView.getPrezzoKg());
		jtf_peso_lotto.setText(dataView.getPesoLotto());
	}
	
	@FXML
	private void confermaBtnClick(MouseEvent event)
	{
		String qta_ordine = jta_qta_ordine.getText().trim().replace(",", ".");
		String prezzo = jtf_prezzo.getText().trim().replace(",", ".");
		
		/*if (!qta_ordine.equals(dataView.getQtaOrdine()))
		{
			try
			{
				Double.parseDouble(qta_ordine);
			}
			catch (NumberFormatException e)
			{
				dialogCreator.showAlertDialog("Attenzione",
						"La nuova quantità dell'ordine deve essere un numero",
						"", Alert.AlertType.WARNING);
				
				return;
			}
			
			if (!controlloDDTSing.changeQtaOrdinata(dataView.getCodice(),
					fornitore.getCodice(), dataView.getNumOrdine(),
					Double.toString(metodi.approssimaDouble(Double.parseDouble(qta_ordine), 2)), id_arrivo))
			{
				dialogCreator.showAlertDialog("Errore",
						"Si è verificato un errore durante la modifica dei dati dell'arrivo selezionato",
						"", Alert.AlertType.ERROR);
				
				return;
			}
		}*/
		
		if (!prezzo.equals(dataView.getPrezzoKg()))
		{
			try
			{
				Double.parseDouble(prezzo);
			}
			catch (NumberFormatException ex)
			{
				dialogCreator.showAlertDialog("Attenzione",
						"Il nuovo valore del prezzo deve essere un numero",
						"", Alert.AlertType.WARNING);
				
				return;
			}
			
			boolean b_res = dialogCreator.showConfirmDialog("",
					"Vuoi rendere definitivo il prezzo inserito?",
					"", "Si", "No");
			boolean res_modifica = true;
			
			if (b_res)
				res_modifica = controlloDDTSing.insertArchivioPrezzi(dataView.getCodice(),
						prezzo, getCurrentDate(), fornitore.getCodice());
			
			res_modifica = res_modifica && controlloDDTSing.updatePrezzoProdottiIn(dataView.getCodice(),
					fornitore.getCodice(), prezzo, id_arrivo, jtf_lotto.getText().trim(), dataView.getPrezzoKg());
			
			if (!res_modifica)
			{
				dialogCreator.showAlertDialog("Errore",
						"Si è verificato un errore durante l'aggiornamento del prezzo del prodotto selezionato",
						"", Alert.AlertType.ERROR);
				
				return;
			}
		}
		
		Stage stage = (Stage) jb_conferma.getScene().getWindow();
		
		stage.close();
	}
	
	@FXML
	private void annullaBtnClick(MouseEvent event)
	{
		Stage stage = (Stage) jb_annulla.getScene().getWindow();
		
		stage.close();
	}
	
	private String getCurrentDate()
	{
		return dateFunction.localDate2String(LocalDate.now(), "yyyy-MM-dd");
	}
}