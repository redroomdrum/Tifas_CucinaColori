package arrivi;

import arrivi.beans.InserimentoArriviData;
import arrivi.beans.InserimentoArriviProdotto;
import fornitore.beans.Fornitore;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.CheckBoxTableCell;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import jfx_table_row.OrdiniApertiTRow;
import jfx_table_row.OrdiniInsProdTRow;
import metodiFX.utils.AutoCompleteCBoxListener;
import metodiFX.utils.DateFunction;
import metodiFX.utils.DialogCreator;
import my.metodi.Metodi;
import sing.FornitoreSing;

import java.net.URL;
import java.time.LocalDate;
import java.util.*;

public class InserimentoArriviController implements Initializable
{
	private final DateFunction dateFunction = DateFunction.getInstance();
	private final FornitoreSing fornitoreSing = FornitoreSing.getInstance(false);
	private final Metodi metodi = new Metodi();
	private TreeMap<Integer, InserimentoArriviData> tm_ordini = new TreeMap<>(Collections.reverseOrder());
	
	@FXML
	private ComboBox<String> jcb_fornitore;
	@FXML
	private TableView<OrdiniApertiTRow> jt_ordini_aperti;
	@FXML
	private TableColumn<OrdiniApertiTRow, String> colOAordine;
	@FXML
	private TableColumn<OrdiniApertiTRow, String> colOAdataOrdine;
	@FXML
	private TableColumn<OrdiniApertiTRow, String> colOAcodice;
	@FXML
	private TableColumn<OrdiniApertiTRow, String> colOAnome;
	@FXML
	private TableColumn<OrdiniApertiTRow, String> colOAqtaOrdine;
	@FXML
	private TableColumn<OrdiniApertiTRow, String> colOAqtaArrivo;
	@FXML
	private TableColumn<OrdiniApertiTRow, Boolean> colOAggiorna;
	@FXML
	private TextField jtf_ddt_num;
	@FXML
	private DatePicker jdc_ddt_data;
	@FXML
	private DatePicker jdc_prod_data;
	@FXML
	private AnchorPane pane_inserimento;
	@FXML
	private TextField jtf_lotto;
	@FXML
	private TextField jtf_scatole;
	@FXML
	private TextField jtf_peso;
	@FXML
	private Button jb_aggiungi;
	@FXML
	private TableView<OrdiniInsProdTRow> jt_ordini_inseriti;
	@FXML
	private TableColumn<OrdiniInsProdTRow, String> colOIOrdine;
	@FXML
	private TableColumn<OrdiniInsProdTRow, String> colOIcodice;
	@FXML
	private TableColumn<OrdiniInsProdTRow, String> colOInome;
	@FXML
	private TableColumn<OrdiniInsProdTRow, String> colOIlotto;
	@FXML
	private TableColumn<OrdiniInsProdTRow, String> colOIlnLotti;
	@FXML
	private TableColumn<OrdiniInsProdTRow, String> colOIlpesoLotti;
	@FXML
	private Button jb_conferma;
	@FXML
	private Button jb_annulla;
	@FXML
	private Button jb_rimuovi_arrivo;
	@FXML
	private TextField jtf_rif_fornitore;
	
	@Override
	public void initialize(URL location, ResourceBundle resources)
	{
		pane_inserimento.setDisable(true);
		jb_rimuovi_arrivo.setVisible(false);
		setJCBFornitori();
		setTableOrdiniAperti();
		setTableProdottiInsert();
		jdc_prod_data.setValue(LocalDate.now());
	}
	
	private void resetView()
	{
		setTableOrdiniAperti();
		resetPaneInserimento();
		setTableProdottiInsert();
		setJCBFornitori();
		jtf_ddt_num.setText("");
		jdc_ddt_data.setValue(null);
		jdc_prod_data.setValue(LocalDate.now());
		pane_inserimento.setDisable(true);
	}
	
	private void resetPaneInserimento()
	{
		jb_rimuovi_arrivo.setVisible(false);
		jtf_lotto.setText("");
		jtf_peso.setText("");
		jtf_scatole.setText("");
	}
	
	private void setJCBFornitori()
	{
		jcb_fornitore.getItems().clear();
		jcb_fornitore.getItems().add("");
		
		ArrayList<Fornitore> al_fornitori = fornitoreSing.getListaFornitori();
		
		al_fornitori.sort(Comparator.comparing(Fornitore::getNome));
		
		for (Fornitore fornitore : al_fornitori)
			jcb_fornitore.getItems().add(fornitore.getNome());
		
		new AutoCompleteCBoxListener(jcb_fornitore);
	}
	
	private void setTableOrdiniAperti()
	{
		jt_ordini_aperti.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);
		jt_ordini_aperti.getItems().clear();
		
		colOAordine.setCellValueFactory(new PropertyValueFactory<>("numeroOrdine"));
		colOAdataOrdine.setCellValueFactory(new PropertyValueFactory<>("dataOrdine"));
		colOAcodice.setCellValueFactory(new PropertyValueFactory<>("codiceProdotto"));
		colOAnome.setCellValueFactory(new PropertyValueFactory<>("nomeProdotto"));
		colOAqtaOrdine.setCellValueFactory(new PropertyValueFactory<>("qtaOrdinata"));
		colOAqtaArrivo.setCellValueFactory(new PropertyValueFactory<>("qtaArrivata"));
		colOAggiorna.setCellFactory(column -> new CheckBoxTableCell<>());
		colOAggiorna.setCellValueFactory(cellData ->
		{
			OrdiniApertiTRow cellValue = cellData.getValue();
			SimpleBooleanProperty property = cellValue.getAggiorna();
			
			property.addListener((observable, oldValue, newValue) -> cellValue.setAggiorna(new SimpleBooleanProperty(newValue)));
			
			return property;
		});
	}
	
	private void setTableProdottiInsert()
	{
		jt_ordini_inseriti.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);
		jt_ordini_inseriti.getItems().clear();
		
		colOIOrdine.setCellValueFactory(new PropertyValueFactory<>("numeroOrdine"));
		colOIcodice.setCellValueFactory(new PropertyValueFactory<>("codiceProdotto"));
		colOInome.setCellValueFactory(new PropertyValueFactory<>("nomeProdotto"));
		colOIlotto.setCellValueFactory(new PropertyValueFactory<>("lotto"));
		colOIlnLotti.setCellValueFactory(new PropertyValueFactory<>("qtaLotti"));
		colOIlpesoLotti.setCellValueFactory(new PropertyValueFactory<>("pesoLotto"));
	}
	
	private void fillTableOrdiniAperti()
	{
		jt_ordini_aperti.getItems().clear();
		
		ArrayList<OrdiniApertiTRow> al_data = new ArrayList<>();
		
		for (Map.Entry<Integer, InserimentoArriviData> entry : tm_ordini.entrySet())
		{
			InserimentoArriviData ordiniData = entry.getValue();
			
			for (InserimentoArriviProdotto ordiniProdotto : entry.getValue().getListaProdotti())
			{
				OrdiniApertiTRow ordiniApertiTRow = new OrdiniApertiTRow();
				
				ordiniApertiTRow.setIdOrdine(ordiniData.getIdOrdine());
				ordiniApertiTRow.setNumeroOrdine(Integer.toString(ordiniData.getIdOrdine()));
				ordiniApertiTRow.setDataOrdine(dateFunction.localDate2String(ordiniData.getDataOrdine(), "yyyy-MM-dd"));
				ordiniApertiTRow.setCodiceProdotto(ordiniProdotto.getCodice());
				ordiniApertiTRow.setNomeProdotto(ordiniProdotto.getNome());
				ordiniApertiTRow.setQtaOrdinata(Double.toString(
						metodi.approssimaDouble(ordiniProdotto.getQtaOrdinata(), 2)));
				ordiniApertiTRow.setQtaArrivata(ordiniProdotto.getQtaArrivata() != -1d ?
						Double.toString(metodi.approssimaDouble(ordiniProdotto.getQtaArrivata(), 2)) :
						"");
				ordiniApertiTRow.setQtaArrivataI(metodi.approssimaDouble(ordiniProdotto.getQtaArrivata(), 2));
				
				al_data.add(ordiniApertiTRow);
			}
		}
		
		al_data.sort(Comparator.comparing(OrdiniApertiTRow::getNomeProdotto));
		jt_ordini_aperti.setItems(FXCollections.observableList(al_data));
	}
	
	@FXML
	private void fornitoreItemChanged(ActionEvent ae)
	{
		String sel_item = jcb_fornitore.getSelectionModel().getSelectedItem();
		
		if (sel_item == null)
			return;
		
		if (sel_item.isEmpty())
			resetView();
		
		Fornitore fornitore = fornitoreSing.getFornitoreByNome(sel_item);
		
		if (fornitore == null)
			return;
		
		resetPaneInserimento();
		pane_inserimento.setDisable(true);
		tm_ordini = new InserimentoArriviQuery().getListaOrdiniAperti(fornitore);
		fillTableOrdiniAperti();
	}
	
	@FXML
	private void ordiniApertiMouseClick(MouseEvent me)
	{
		OrdiniApertiTRow ordiniApertiTRow = jt_ordini_aperti.getSelectionModel().getSelectedItem();
		
		if (ordiniApertiTRow == null)
			return;
		
		resetPaneInserimento();
		pane_inserimento.setDisable(false);
	}
	
	@FXML
	private void aggiungiBtnClick(MouseEvent me)
	{
		String lotto = jtf_lotto.getText().trim();
		String num_lotti = jtf_scatole.getText().trim();
		String peso_lotto = jtf_peso.getText().trim();
		
		if (lotto.isEmpty() || num_lotti.isEmpty() || peso_lotto.isEmpty())
		{
			DialogCreator.showAlertDialog("Attenzione",
					"Dati mancanti\nCompilare tutti campi presenti per poter procedere",
					"", Alert.AlertType.WARNING);
			
			return;
		}
		
		if (!isNumberOk(num_lotti))
		{
			DialogCreator.showAlertDialog("Attenzione",
					"Formato numero di scatole errato\nIl numero di scatole deve essere un numero intero maggiore di zero ",
					"", Alert.AlertType.WARNING);
			
			return;
		}
		
		if (!isNumberOkDouble(peso_lotto))
		{
			DialogCreator.showAlertDialog("Attenzione",
					"Formato peso scatola errato\nIl peso della scatola deve essere un numero maggiore di zero ",
					"", Alert.AlertType.WARNING);
			
			return;
		}
		
		peso_lotto = Double.toString(metodi.approssimaDouble(Double.parseDouble(peso_lotto), 2));
		
		OrdiniApertiTRow ordiniApertiTRow = jt_ordini_aperti.getSelectionModel().getSelectedItem();
		double qta_inserita = metodi.approssimaDouble(
				Double.parseDouble(num_lotti) * Double.parseDouble(peso_lotto.replace(",", ".")), 2);
		double qta_max_insert = metodi.approssimaDouble(
				Double.parseDouble(ordiniApertiTRow.getQtaOrdinata().replace(",", ".")), 2);
		
		if (!ordiniApertiTRow.getQtaArrivata().isEmpty())
			qta_max_insert -= metodi.approssimaDouble(
					Double.parseDouble(ordiniApertiTRow.getQtaArrivata().replace(",", ".")), 2);
		
		if (qta_inserita > qta_max_insert && !jb_rimuovi_arrivo.isVisible())
		{
			boolean b_res = DialogCreator.showConfirmDialog("Attenzione",
					"Quantità inserita maggiore della quantità dell'ordine\n" +
							"Vuoi aggiornare la quantità dell'ordine selezionato?",
					"", "Si", "No");
			
			if (b_res)
			{
				Fornitore fornitore = fornitoreSing.getFornitoreByNome(jcb_fornitore.getSelectionModel().getSelectedItem());
				InserimentoArriviQuery ordiniQuery = new InserimentoArriviQuery();
				
				if (!ordiniQuery.updateQtaOrdine(ordiniApertiTRow.getIdOrdine(),
						qta_inserita,
						ordiniApertiTRow.getCodiceProdotto(),
						fornitore.getCodice()))
				{
					DialogCreator.showAlertDialog("Errore",
							"Si è verificato un errore durante l'aggiornamento della quantità dell'ordine selezionato",
							"", Alert.AlertType.ERROR);
					
					return;
				}
				
				ordiniApertiTRow.setQtaOrdinata(Double.toString(qta_inserita));
				jt_ordini_aperti.refresh();
			}
		}
		
		if (jb_rimuovi_arrivo.isVisible())
		{
			double new_qta_arrivata = metodi.approssimaDouble(
					Double.parseDouble(ordiniApertiTRow.getQtaArrivata().replace(",", ".")), 2);
			OrdiniInsProdTRow ordiniInsProdTRow = jt_ordini_inseriti.getSelectionModel().getSelectedItem();
			
			new_qta_arrivata -= metodi.approssimaDouble((
					Double.parseDouble(ordiniInsProdTRow.getPesoLotto().replace(",", "."))
					* Double.parseDouble(ordiniInsProdTRow.getQtaLotti().replace(",", "."))), 2);
			new_qta_arrivata += metodi.approssimaDouble(qta_inserita, 2);
			
			ordiniApertiTRow.setQtaArrivata(Double.toString(new_qta_arrivata));
			jt_ordini_aperti.refresh();
			
			ordiniInsProdTRow.setPesoLotto(peso_lotto);
			ordiniInsProdTRow.setQtaLotti(num_lotti);
			ordiniInsProdTRow.setLotto(lotto);
			
			jt_ordini_inseriti.refresh();
		}
		else
		{
			OrdiniInsProdTRow ordiniInsProdTRow = new OrdiniInsProdTRow();
			
			ordiniInsProdTRow.setCodiceProdotto(ordiniApertiTRow.getCodiceProdotto());
			ordiniInsProdTRow.setIdOrdine(ordiniApertiTRow.getIdOrdine());
			ordiniInsProdTRow.setLotto(lotto);
			ordiniInsProdTRow.setNomeProdotto(ordiniApertiTRow.getNomeProdotto());
			ordiniInsProdTRow.setNumeroOrdine(ordiniApertiTRow.getNumeroOrdine());
			ordiniInsProdTRow.setPesoLotto(peso_lotto);
			ordiniInsProdTRow.setQtaLotti(num_lotti);
			
			jt_ordini_inseriti.getItems().add(ordiniInsProdTRow);
			
			double new_qta_arrivata = metodi.approssimaDouble(qta_inserita, 2);
			
			if (!ordiniApertiTRow.getQtaArrivata().isEmpty() && !ordiniApertiTRow.getQtaArrivata().equals("-1"))
				new_qta_arrivata += metodi.approssimaDouble(Double.parseDouble(ordiniApertiTRow.getQtaArrivata()), 2);
			
			ordiniApertiTRow.setQtaArrivata(Double.toString(new_qta_arrivata));
			jt_ordini_aperti.refresh();
		}
		
		double qta_ordine_db = metodi.approssimaDouble(
				Double.parseDouble(ordiniApertiTRow.getQtaOrdinata().replace(",", ".")), 2);
		double qta_ordine_ins = metodi.approssimaDouble(
				Double.parseDouble(ordiniApertiTRow.getQtaArrivata().replace(",", ".")), 2);
		
		if (qta_ordine_ins > qta_ordine_db)
		{
			boolean b_res = DialogCreator.showConfirmDialog("Attenzione",
					"Quantità inserita maggiore della quantià dell'ordine\n" +
							"Vuoi aggiornare la quantità dell'ordine selezionato?",
					"", "Si", "No");
			
			if (b_res)
			{
				Fornitore fornitore = fornitoreSing.getFornitoreByNome(jcb_fornitore.getSelectionModel().getSelectedItem());
				InserimentoArriviQuery ordiniQuery = new InserimentoArriviQuery();
				
				if (!ordiniQuery.updateQtaOrdine(ordiniApertiTRow.getIdOrdine(),
						qta_ordine_ins,
						ordiniApertiTRow.getCodiceProdotto(),
						fornitore.getCodice()))
				{
					DialogCreator.showAlertDialog("Errore",
							"Si è verificato un errore durante l'aggiornamento della quantità dell'ordine selezionato",
							"", Alert.AlertType.ERROR);
					
					return;
				}
				
				ordiniApertiTRow.setQtaOrdinata(Double.toString(qta_ordine_ins));
				jt_ordini_aperti.refresh();
			}
		}
		
		resetPaneInserimento();
		pane_inserimento.setDisable(true);
	}
	
	private boolean isNumberOk(String s)
	{
		try
		{
			int i_temp = Integer.parseInt(s);
			
			return i_temp > 0;
		}
		catch (NumberFormatException e)
		{
			return false;
		}
	}
	
	private boolean isNumberOkDouble(String s)
	{
		try
		{
			double i_temp = Double.parseDouble(s.replace(",", "."));
			
			return i_temp > 0;
		}
		catch (NumberFormatException e)
		{
			return false;
		}
	}
	
	private boolean areCampiOk(String num_ddt, LocalDate ld_data_ddt, LocalDate ld_data_ins, ObservableList<OrdiniInsProdTRow> al_prod)
	{
		if (num_ddt.isEmpty() || ld_data_ddt == null || ld_data_ins == null || al_prod.isEmpty())
		{
			DialogCreator.showAlertDialog("Attenzione",
					"Per poter procedere con l'inserimento dell'arrivo è necessario compilare tutti i campi",
					"", Alert.AlertType.WARNING);
			
			return false;
		}
		
		if (!isDataOk(ld_data_ddt) || !isDataOk(ld_data_ins))
		{
			DialogCreator.showAlertDialog("Attenzione",
					"Le date non devono essere successive alla data odierna",
					"", Alert.AlertType.WARNING);
			
			return false;
		}
		
		if (fornitoreSing.getFornitoreByNome(jcb_fornitore.getSelectionModel().getSelectedItem()) == null)
		{
			DialogCreator.showAlertDialog("Errore",
					"Si è verificato un errore durante l'inserimento dell'arrivo per l'ordine selezionato",
					"", Alert.AlertType.ERROR);
			
			return false;
		}
		
		return true;
	}
	
	@FXML
	private void confermaInserimentoBtnClick(MouseEvent me)
	{
		String num_ddt = jtf_ddt_num.getText().trim();
		String rif_fornitore = jtf_rif_fornitore.getText().trim();
		LocalDate ld_data_ddt = jdc_ddt_data.getValue();
		LocalDate ld_data_ins = jdc_prod_data.getValue();
		ObservableList<OrdiniInsProdTRow> al_prod = jt_ordini_inseriti.getItems();
		
		if (!areCampiOk(num_ddt, ld_data_ddt, ld_data_ins, al_prod))
			return;
		
		InserimentoArriviQuery ordiniQuery = new InserimentoArriviQuery();
		Fornitore fornitore = fornitoreSing.getFornitoreByNome(jcb_fornitore.getSelectionModel().getSelectedItem());
		Integer id_arrivo = ordiniQuery.insertProdottiArrivo(num_ddt,
				dateFunction.localDate2String(ld_data_ddt, "yyyy-MM-dd"),
				dateFunction.localDate2String(ld_data_ins, "yyyy-MM-dd"),
				fornitore.getCodice(),
				rif_fornitore);
		
		if (id_arrivo == null)
		{
			DialogCreator.showAlertDialog("Errore",
					"Si è verificato un errore durante l'inserimento dell'arrivo per l'ordine selezionato",
					"", Alert.AlertType.ERROR);
			
			return;
		}
		
		OrdiniApertiTRow sel_ordine = jt_ordini_aperti.getSelectionModel().getSelectedItem();
		ArrayList<TreeMap<String, String>> al_insert = new ArrayList<>();
		
		for (OrdiniInsProdTRow ordiniInsProdTRow : al_prod)
		{
			TreeMap<String, String> tm_row = new TreeMap<>();
			
			tm_row.put("codice_prodotto", ordiniInsProdTRow.getCodiceProdotto());
			tm_row.put("lotto", ordiniInsProdTRow.getLotto());
			tm_row.put("numero_lotti", ordiniInsProdTRow.getQtaLotti());
			tm_row.put("id_ordine", ordiniInsProdTRow.getNumeroOrdine());
			tm_row.put("peso_lotto", Double.toString(
					metodi.approssimaDouble(Double.parseDouble(ordiniInsProdTRow.getPesoLotto()), 2)));
			tm_row.put("data_arrivo", dateFunction.localDate2String(ld_data_ins, "yyyy-MM-dd") + " 00:00:00");
			tm_row.put("data_arrivo_bolla", dateFunction.localDate2String(ld_data_ins, "yyyy-MM-dd"));
			tm_row.put("codice_fornitore", fornitore.getCodice());
			tm_row.put("id_arrivo", id_arrivo.toString());
			
			String prezzo = ordiniQuery.getPrezzo(ordiniInsProdTRow.getCodiceProdotto(),
					fornitore.getCodice(),
					sel_ordine.getDataOrdine());
			
			if (prezzo == null)
				prezzo = "0.0";
			
			tm_row.put("prezzo", prezzo);
			al_insert.add(tm_row);
		}
		
		if (!ordiniQuery.insertProdottiIn(al_insert))
		{
			DialogCreator.showAlertDialog("Errore",
					"Si è verificato un errore durante l'inserimento dell'arrivo per l'ordine selezionato",
					"", Alert.AlertType.ERROR);
			
			return;
		}
		
		boolean b_res_update = true;
		
		for (OrdiniApertiTRow ordiniApertiTRow : jt_ordini_aperti.getItems())
			if (ordiniApertiTRow.getAggiorna().getValue())
			{
				Double new_qta_ordine = ordiniQuery.getQtaOrdine(ordiniApertiTRow.getIdOrdine(),
						ordiniApertiTRow.getCodiceProdotto(),
						fornitore.getCodice());
				
				if (new_qta_ordine != null)
					if (!ordiniQuery.updateQtaOrdine(ordiniApertiTRow.getIdOrdine(),
							metodi.approssimaDouble(new_qta_ordine, 2),
							ordiniApertiTRow.getCodiceProdotto(),
							fornitore.getCodice()))
						b_res_update = false;
			}
		
		if (b_res_update)
			DialogCreator.showAlertDialog("",
					"L'arrivo per l'ordine selezionato è stato inserito correttamente",
					"", Alert.AlertType.INFORMATION);
		else
			DialogCreator.showAlertDialog("Errore",
					"Si è verificato un errore durante l'aggiornamento della quantità degli ordini",
					"", Alert.AlertType.ERROR);
		
		resetView();
		jcb_fornitore.getSelectionModel().select(fornitore.getNome());
		fornitoreItemChanged(null);
	}
	
	private boolean isDataOk(LocalDate localDate)
	{
		return localDate.isBefore(LocalDate.now()) || localDate.equals(LocalDate.now());
	}
	
	@FXML
	private void annullaInserimento(MouseEvent me)
	{
		String curr_sel_fornitore = jcb_fornitore.getSelectionModel().getSelectedItem();
		
		resetView();
		
		if (curr_sel_fornitore != null && !curr_sel_fornitore.trim().isEmpty())
		{
			jcb_fornitore.getSelectionModel().select(curr_sel_fornitore);
			fornitoreItemChanged(null);
		}
	}
	
	@FXML
	private void ordiniInseritiMouseClick(MouseEvent me)
	{
		OrdiniInsProdTRow sel_row = jt_ordini_inseriti.getSelectionModel().getSelectedItem();
		
		if (sel_row == null)
			return;
		
		pane_inserimento.setDisable(false);
		jb_rimuovi_arrivo.setVisible(true);
		jtf_lotto.setText(sel_row.getLotto());
		jtf_scatole.setText(sel_row.getQtaLotti());
		jtf_peso.setText(sel_row.getPesoLotto());
	}
	
	@FXML
	private void rimuoviArrivoBtnClick(MouseEvent me)
	{
		OrdiniInsProdTRow sel_row = jt_ordini_inseriti.getSelectionModel().getSelectedItem();
		OrdiniApertiTRow ordiniApertiTRow = jt_ordini_aperti.getSelectionModel().getSelectedItem();
		double qta_arrivata = 0;
		
		if (!ordiniApertiTRow.getQtaArrivata().isEmpty())
			qta_arrivata = metodi.approssimaDouble(
					Double.parseDouble(ordiniApertiTRow.getQtaArrivata().replace(",", ".")), 2);
		
		qta_arrivata -= metodi.approssimaDouble(
				Double.parseDouble(sel_row.getQtaLotti().replace(",", ".")) *
						Double.parseDouble(sel_row.getPesoLotto().replace(",", ".")), 2);
		
		if (qta_arrivata > 0)
			ordiniApertiTRow.setQtaArrivata(Double.toString(qta_arrivata));
		else
			ordiniApertiTRow.setQtaArrivata("");
		
		jt_ordini_aperti.refresh();
		jt_ordini_inseriti.getItems().removeAll(sel_row);
		resetPaneInserimento();
		pane_inserimento.setDisable(true);
	}
}
