package info_prod;

import info_prod.query.StoricoPrezziQ;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.input.MouseEvent;
import jfx_table_row.StoricoPrezziTRow;
import metodiFX.utils.DateFunction;
import metodiFX.utils.DialogCreator;
import metodiFX.utils.LoadingWindow;
import sing.FornitoreSing;

import javax.swing.*;
import java.net.URL;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Map;
import java.util.ResourceBundle;
import java.util.TreeMap;

public class StoricoPrezziController implements Initializable
{
	private final DialogCreator dialogCreator = DialogCreator.getInstance();
	private final DateFunction dateFunction = DateFunction.getInstance();
	private String codice_prodotto = "";
	private String codice_fornitore = "";
	
	@FXML
	private DatePicker jdc_data;
	@FXML
	private TextField jtf_prezzo;
	@FXML
	private Button jb_inserisci;
	@FXML
	private TableView<StoricoPrezziTRow> jt_storico;
	@FXML
	private TableColumn<StoricoPrezziTRow, String> colData;
	@FXML
	private TableColumn<StoricoPrezziTRow, String> colPrezzo;
	
	@Override
	public void initialize(URL location, ResourceBundle resources) { }
	
	public void initController(String codice_prodotto, String fornitore)
	{
		this.codice_prodotto = codice_prodotto;
		this.codice_fornitore = FornitoreSing.getInstance(false).getFornitoreByNome(fornitore).getCodice();
		
		initTableView();
		showStoricoPrezzi();
	}
	
	private void initTableView()
	{
		jt_storico.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);
		jt_storico.getItems().clear();
		
		colData.setCellValueFactory(item -> item.getValue().dataProperty());
		colPrezzo.setCellValueFactory(item -> item.getValue().prezzoProperty());
	}
	
	private void showStoricoPrezzi()
	{
		JFrame loadingWindow = new LoadingWindow().getInitWindow();
		Platform.runLater(() ->
		{
			TreeMap<LocalDate, Double> tm_prezzi = StoricoPrezziQ.getStoricoPrezzi(codice_prodotto, codice_fornitore);
			
			if (tm_prezzi == null)
			{
				loadingWindow.dispose();
				
				return;
			}
			
			ArrayList<StoricoPrezziTRow> al_row = new ArrayList<>();
			
			for (Map.Entry<LocalDate, Double> entry : tm_prezzi.entrySet())
			{
				StoricoPrezziTRow row = new StoricoPrezziTRow();
				
				row.setData(dateFunction.localDate2String(entry.getKey(), "yyyy-MM-dd"));
				row.setPrezzo(entry.getValue().toString());
				
				al_row.add(row);
			}
			
			jt_storico.setItems(FXCollections.observableArrayList(al_row));
			
			loadingWindow.dispose();
		});
	}
	
	@FXML
	private void inserisciPrezzoBtnClick(MouseEvent mouseEvent)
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
		
		if (s_prezzo.isEmpty())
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
		
		if (!StoricoPrezziQ.insertPrezzo(codice_prodotto, codice_fornitore,
				dateFunction.localDate2String(d_prezzo, "yyyy-MM-dd"), prezzo))
		{
			dialogCreator.showAlertDialog("Errore",
					"Si è verificato un errore durante l'inserimento del prezzo",
					"", Alert.AlertType.ERROR);
			
			return;
		}
		
		dialogCreator.showAlertDialog("",
				"Prezzo inserito correttamente",
				"", Alert.AlertType.CONFIRMATION);
		
		showStoricoPrezzi();
	}
}