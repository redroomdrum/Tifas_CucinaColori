package arrivi;

import arrivi.beans.ControlloDDTDati;
import arrivi.beans.ControlloDDTOrdine;
import cucinacolorigestione.CucinaColoriGestione;
import device.utils.CustomLogger;
import device.utils.ScreenUtils;
import fornitore.beans.Fornitore;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.CheckBoxTableCell;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;
import jfx_table_row.ControlloDDTListTRow;
import jfx_table_row.ControlloDDTSpecTRow;
import metodiFX.login.singleton.UserSing;
import metodiFX.utils.AutoCompleteCBoxListener;
import metodiFX.utils.DateFunction;
import metodiFX.utils.DialogCreator;
import my.metodi.Metodi;
import sing.ControlloDDTSing;
import sing.FornitoreSing;

import java.io.IOException;
import java.net.URL;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Locale;
import java.util.ResourceBundle;

public class ControlloDDTController implements Initializable
{
	private final DialogCreator dialogCreator = DialogCreator.getInstance();
	private final DateFunction dateFunction = DateFunction.getInstance();
	private ControlloDDTSing controlloDDTSing = ControlloDDTSing.getInstance(true);
	private final Metodi metodi = new Metodi();
	
	@FXML
	private ComboBox<String> jcb_fornitore;
	@FXML
	private DatePicker jdc_ddt_data;
	@FXML
	private TextField jtf_ddt_numero;
	@FXML
	private Button jb_reset;
	@FXML
	private Button jb_applica;
	@FXML
	private TableView<ControlloDDTListTRow> jt_ddt_view;
	@FXML
	private TableColumn<ControlloDDTListTRow, String> colDDTFornitore;
	@FXML
	private TableColumn<ControlloDDTListTRow, String> colDDTNumero;
	@FXML
	private TableColumn<ControlloDDTListTRow, String> colDDTData;
	@FXML
	private TableColumn<ControlloDDTListTRow, String> colDDTArrivoData;
	@FXML
	private TableColumn<ControlloDDTListTRow, Boolean> colDDTControllato;
	@FXML
	private TableColumn<ControlloDDTListTRow, Boolean> colRifFornitore;
	@FXML
	private TableView<ControlloDDTSpecTRow> jt_ddt_spec;
	@FXML
	private TableColumn<ControlloDDTSpecTRow, String> colSpecOrdine;
	@FXML
	private TableColumn<ControlloDDTSpecTRow, String> colSpecCodice;
	@FXML
	private TableColumn<ControlloDDTSpecTRow, String> colSpecNome;
	@FXML
	private TableColumn<ControlloDDTSpecTRow, String> colSpecQtaOrdine;
	@FXML
	private TableColumn<ControlloDDTSpecTRow, String> colSpecLotto;
	@FXML
	private TableColumn<ControlloDDTSpecTRow, String> colSpecNumLotti;
	@FXML
	private TableColumn<ControlloDDTSpecTRow, String> colSpecPesoLotto;
	@FXML
	private TableColumn<ControlloDDTSpecTRow, String> colSpecQtaArrivo;
	@FXML
	private TableColumn<ControlloDDTSpecTRow, String> colSpecEuroKG;
	@FXML
	private TableColumn<ControlloDDTSpecTRow, String> colSpecTotale;
	@FXML
	private Label jl_tot_fattura;
	@FXML
	private Button jb_conf_controllo;
	@FXML
	private Button jb_insert_arrivi;
	@FXML
	private ComboBox<String> jcb_stato_fattura;
	@FXML
	private Button jb_edit_ddt;
	
	@Override
	public void initialize(URL url, ResourceBundle rb)
	{
		jcb_stato_fattura.getItems().add("Tutto");
		jcb_stato_fattura.getItems().add("Non controllata");
		jcb_stato_fattura.getItems().add("Controllata");
		
		jcb_stato_fattura.getSelectionModel().select("Non controllata");
		jb_conf_controllo.setVisible(false);
		
		setJCBFornitori();
		setTableListDDT();
		setTableSpecDDT();
		
		String fornitore = jcb_fornitore.getSelectionModel().getSelectedItem();
		String ddt_numero = jtf_ddt_numero.getText().trim();
		String stato_fattura = jcb_stato_fattura.getSelectionModel().getSelectedItem();
		LocalDate ddt_data = jdc_ddt_data.getValue();
		
		fillListDDTTable(filtraDati(fornitore, ddt_numero, stato_fattura, ddt_data));
		
		UserSing userSing = UserSing.getInstance(false, "");
		
		if (userSing.getUtenteLoggato().getIdGruppo() == 3)
		{
			jb_conf_controllo.setDisable(true);
			jb_edit_ddt.setDisable(true);
			jb_insert_arrivi.setDisable(true);
			jt_ddt_spec.setOnMouseClicked(null);
		}
	}
	
	private void setJCBFornitori()
	{
		jcb_fornitore.getItems().clear();
		jcb_fornitore.getItems().add("");
		
		ArrayList<String> al_fornitori = new ArrayList<>();
		
		for (Fornitore fornitore : FornitoreSing.getInstance(false).getListaFornitori())
			al_fornitori.add(fornitore.getNome());
		
		Collections.sort(al_fornitori);
		
		for (String s : al_fornitori)
			jcb_fornitore.getItems().add(s);
		
		jcb_fornitore.getSelectionModel().select("");
		
		new AutoCompleteCBoxListener(jcb_fornitore);
	}
	
	private void setTableListDDT()
	{
		jt_ddt_view.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);
		jt_ddt_view.getItems().clear();
		
		colDDTFornitore.setCellValueFactory(new PropertyValueFactory<>("fornitore"));
		colDDTNumero.setCellValueFactory(new PropertyValueFactory<>("numeroDDT"));
		colRifFornitore.setCellValueFactory(new PropertyValueFactory<>("rifEsterno"));
		colDDTData.setCellValueFactory(new PropertyValueFactory<>("dataDDT"));
		colDDTArrivoData.setCellValueFactory(new PropertyValueFactory<>("dataArrivo"));
		colDDTControllato.setCellFactory(column -> new CheckBoxTableCell<>());
		colDDTControllato.setCellValueFactory(cellData ->
		{
			ControlloDDTListTRow cellValue = cellData.getValue();
			SimpleBooleanProperty property = cellValue.getControllato();
			
			property.addListener((observable, oldValue, newValue) -> cellValue.setControllato(new SimpleBooleanProperty(newValue)));
			
			return property;
		});
	}
	
	private void setTableSpecDDT()
	{
		jt_ddt_spec.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);
		jt_ddt_spec.getItems().clear();
		
		colSpecOrdine.setCellValueFactory(new PropertyValueFactory<>("numOrdine"));
		colSpecCodice.setCellValueFactory(new PropertyValueFactory<>("codice"));
		colSpecNome.setCellValueFactory(new PropertyValueFactory<>("nome"));
		colSpecQtaOrdine.setCellValueFactory(new PropertyValueFactory<>("qtaOrdine"));
		colSpecLotto.setCellValueFactory(new PropertyValueFactory<>("lotto"));
		colSpecNumLotti.setCellValueFactory(new PropertyValueFactory<>("numLotti"));
		colSpecPesoLotto.setCellValueFactory(new PropertyValueFactory<>("pesoLotto"));
		colSpecQtaArrivo.setCellValueFactory(new PropertyValueFactory<>("qtaArrivata"));
		colSpecEuroKG.setCellValueFactory(new PropertyValueFactory<>("prezzoKg"));
		colSpecTotale.setCellValueFactory(new PropertyValueFactory<>("prezzoTot"));
	}
	
	@FXML
	private void resetFiltriBtnClick(MouseEvent event)
	{
		jcb_fornitore.getSelectionModel().select("");
		jtf_ddt_numero.setText("");
		jcb_stato_fattura.getSelectionModel().select("Tutto");
		jdc_ddt_data.setValue(null);
	}
	
	@FXML
	private void applicaFiltriBtnClick(MouseEvent event)
	{
		String fornitore = jcb_fornitore.getSelectionModel().getSelectedItem();
		String ddt_numero = jtf_ddt_numero.getText().trim();
		String stato_fattura = jcb_stato_fattura.getSelectionModel().getSelectedItem();
		LocalDate ddt_data = jdc_ddt_data.getValue();
		
		fillListDDTTable(filtraDati(fornitore, ddt_numero, stato_fattura, ddt_data));
	}
	
	private ArrayList<ControlloDDTDati> filtraDati(String fornitore, String ddt, String stato_fattura, LocalDate dataDDT)
	{
		ArrayList<ControlloDDTDati> al_out = new ArrayList<>();
		ArrayList<ControlloDDTDati> al_all = controlloDDTSing.getListaDDT();
		Fornitore fornitore_filter = FornitoreSing.getInstance(false).getFornitoreByNome(fornitore);
		
		for (ControlloDDTDati cddt : al_all)
		{
			if (fornitore_filter != null)
				if (!cddt.getFornitore().getCodice().equals(fornitore_filter.getCodice()))
					continue;
			
			if (!ddt.isEmpty())
				if (!cddt.getDdtNumero().equals(ddt))
					continue;
			
			if (dataDDT != null)
			{
				String data_filer = dateFunction.localDate2String(dataDDT, "yyyy-MM-dd");
				String data_ddt = dateFunction.localDate2String(cddt.getDdtData(), "yyyy-MM-dd");
				
				if (!data_ddt.equals(data_filer))
					continue;
			}
			
			if (!stato_fattura.equals("Tutto"))
			{
				if (stato_fattura.equals("Controllata"))
				{
					if (!cddt.isChecked())
						continue;
				}
				else if (stato_fattura.equals("Non controllata"))
				{
					if (cddt.isChecked())
						continue;
				}
			}
			
			al_out.add(cddt);
		}
		
		return al_out;
	}
	
	private void fillListDDTTable(ArrayList<ControlloDDTDati> al_dati)
	{
		ArrayList<ControlloDDTListTRow> al_data = new ArrayList<>();
		
		for (ControlloDDTDati ddt : al_dati)
		{
			ControlloDDTListTRow row = new ControlloDDTListTRow();
			
			row.setIdDDT(ddt.getId());
			row.setFornitore(ddt.getFornitore().getNome());
			row.setNumeroDDT(ddt.getDdtNumero());
			row.setDataDDT(dateFunction.localDate2String(ddt.getDdtData(), "yyyy-MM-dd"));
			row.setDataArrivo(dateFunction.localDate2String(ddt.getDataArrivo(), "yyyy-MM-dd"));
			row.setControllato(new SimpleBooleanProperty(ddt.isChecked()));
			row.setRifEsterno(ddt.getRifFornitore());
			al_data.add(row);
		}
		
		jt_ddt_view.setItems(FXCollections.observableArrayList(al_data));
	}
	
	@FXML
	private void jtDDTMouseClick(MouseEvent event)
	{
		ControlloDDTListTRow sel_row = jt_ddt_view.getSelectionModel().getSelectedItem();
		
		if (sel_row == null)
			return;
		
		ControlloDDTDati ddt_dati = controlloDDTSing.getDDTById(sel_row.getIdDDT());
		
		if (ddt_dati != null)
			fillTableSpecDDT(ddt_dati);
		else
		{
			jt_ddt_spec.getItems().clear();
			jb_conf_controllo.setVisible(false);
		}
	}
	
	private void fillTableSpecDDT(ControlloDDTDati ddt_dati)
	{
		ArrayList<ControlloDDTSpecTRow> al_data = new ArrayList<>();
		ArrayList<ControlloDDTOrdine> al_ordini = ddt_dati.getListaOrdini();
		double d_tot_prezzo = 0d;
		DecimalFormat formatter = (DecimalFormat) NumberFormat.getInstance(Locale.ITALIAN);
		DecimalFormatSymbols symbols = formatter.getDecimalFormatSymbols();
		
		symbols.setGroupingSeparator('.');
		formatter.setDecimalFormatSymbols(symbols);
		
		for (ControlloDDTOrdine ordine : al_ordini)
		{
			ControlloDDTSpecTRow row = new ControlloDDTSpecTRow();
			
			row.setNumOrdine(Integer.toString(ordine.getIdOrdine()));
			row.setCodice(ordine.getCodice());
			row.setNome(ordine.getNome());
			row.setQtaOrdine(Double.toString(metodi.approssimaDouble(ordine.getQtaOrdinata(), 2)));
			row.setLotto(ordine.getLotto());
			row.setNumLotti(Integer.toString(ordine.getNumeroLotti()));
			row.setPesoLotto(Double.toString(metodi.approssimaDouble(ordine.getPesoLotto(), 2)));
			row.setQtaArrivata(Double.toString(metodi.approssimaDouble(
					((double)ordine.getNumeroLotti()) * ordine.getPesoLotto(), 2)));
			row.setPrezzoKg(ordine.getPrezzo() != null ? Double.toString(ordine.getPrezzo()) : "");
			
			String s_totale = "";
			
			if (ordine.getPrezzo() != null)
			{
				double d_totale = ordine.getPrezzo() * (((double)ordine.getNumeroLotti()) * ordine.getPesoLotto());
				
				s_totale = formatter.format(d_totale);
				d_tot_prezzo += d_totale;
			}
			
			row.setPrezzoTot(s_totale);
			
			al_data.add(row);
		}
		
		ObservableList<ControlloDDTSpecTRow> data = FXCollections.observableArrayList(al_data);
		
		jt_ddt_spec.setItems(data);
		
		if (d_tot_prezzo == 0d)
			jl_tot_fattura.setText("Totale fattura: n.d.");
		else
			jl_tot_fattura.setText("Totale fattura: " + formatter.format(d_tot_prezzo));
		
		if (ddt_dati.isChecked())
		{
			jb_conf_controllo.setText("Annulla fattura");
			jb_conf_controllo.setStyle("-fx-background-color: #FF3129;");
		}
		else
		{
			jb_conf_controllo.setText("Conferma fattura");
			jb_conf_controllo.setStyle("-fx-background-color: #00BA65;");
		}
		
		jb_conf_controllo.setVisible(true);
	}
	
	@FXML
	private void confermaControlloBtnClick(MouseEvent event)
	{
		ControlloDDTListTRow sel_item = jt_ddt_view.getSelectionModel().getSelectedItem();
		
		if (sel_item == null)
			return;
		
		String check_fattura_val = "";
		
		if (jb_conf_controllo.getText().equals("Annulla fattura"))
			check_fattura_val = "f";
		else
			check_fattura_val = "t";
		
		if (!controlloDDTSing.updateControllo(sel_item.getIdDDT(), check_fattura_val))
		{
			dialogCreator.showAlertDialog("Errore",
					"Errore aggiornamento stato fatture",
					"Si è verificato un errore durante l'aggiornamento dello stato delle fatture",
					Alert.AlertType.ERROR);
			
			return;
		}
		
		controlloDDTSing = ControlloDDTSing.getInstance(true);
		
		jt_ddt_spec.getItems().clear();
		jt_ddt_view.getItems().clear();
		
		applicaFiltriBtnClick(event);
	}
	
	@FXML
	private void jtDDTSpecMouseClick(MouseEvent event)
	{
		ControlloDDTSpecTRow sel_row = jt_ddt_spec.getSelectionModel().getSelectedItem();
		ControlloDDTListTRow sel_row_ddt = jt_ddt_view.getSelectionModel().getSelectedItem();
		
		if (sel_row == null || sel_row_ddt == null)
			return;
		
		try
		{
			FXMLLoader loader = new FXMLLoader(CucinaColoriGestione.class.getResource("ControlloDDTProdotto.fxml"));
			Parent root = loader.load();
			ControlloDDTProdottoController controller = loader.getController();
			
			controller.initView(sel_row,
					FornitoreSing.getInstance(false).getFornitoreByNome(sel_row_ddt.getFornitore()),
					Integer.toString(sel_row_ddt.getIdDDT()));
			
			Scene scene = new Scene(root);
			Stage stage_new = new Stage();
			
			stage_new.setScene(scene);
			stage_new.setResizable(false);
			stage_new.centerOnScreen();
			
			if (!ScreenUtils.getInstance().isFXMLWindowSizeOk(stage_new))
			{
				boolean b_res = dialogCreator.showConfirmDialog("Attenzione",
						"La finestra che si sta per aprire risulta\n" +
								"essere di dimensioni maggiori a quelle del proprio schermo.\n" +
								"Vuoi procedere lo stesso?",
						"", "Si", "No");
				
				if (!b_res)
					return;
			}
			
			stage_new.showAndWait();
			
			controlloDDTSing = ControlloDDTSing.getInstance(true);
			jt_ddt_spec.getItems().clear();
			jtDDTMouseClick(event);
		}
		catch (IOException ex)
		{
			ex.printStackTrace();
			CustomLogger.getInstance("CucinaColoriGestione").addIOExceptionLog(ex,"");
		}
	}
	
	@FXML
	private void inserimentoArriviBtnClick(MouseEvent event)
	{
		try
		{
			FXMLLoader loader = new FXMLLoader(CucinaColoriGestione.class.getResource("InserimentoArrivi.fxml"));
			Parent root = loader.load();
			
			Scene scene = new Scene(root);
			Stage stage_new = new Stage();
			
			stage_new.setScene(scene);
			stage_new.setResizable(false);
			stage_new.centerOnScreen();
			
			if (!ScreenUtils.getInstance().isFXMLWindowSizeOk(stage_new))
			{
				boolean b_res = dialogCreator.showConfirmDialog("Attenzione",
						"La finestra che si sta per aprire risulta\n" +
								"essere di dimensioni maggiori a quelle del proprio schermo.\n" +
								"Vuoi procedere lo stesso?",
						"", "Si", "No");
				
				if (!b_res)
					return;
			}
			
			stage_new.showAndWait();
			
			controlloDDTSing = ControlloDDTSing.getInstance(true);
			jt_ddt_spec.getItems().clear();
			jtDDTMouseClick(event);
		}
		catch (IOException ex)
		{
			ex.printStackTrace();
			CustomLogger.getInstance("CucinaColoriGestione").addIOExceptionLog(ex,"");
		}
	}
	
	@FXML
	private void editDDTBtnClick(MouseEvent event)
	{
		ControlloDDTListTRow sel_row = jt_ddt_view.getSelectionModel().getSelectedItem();
		
		if (sel_row == null)
			return;
		
		try
		{
			FXMLLoader loader = new FXMLLoader(CucinaColoriGestione.class.getResource("ControlloDDTEdit.fxml"));
			Parent root = loader.load();
			ControlloDDTEditController controller = loader.getController();
			
			controller.initView(sel_row);
			
			Scene scene = new Scene(root);
			Stage stage_new = new Stage();
			
			stage_new.setScene(scene);
			stage_new.setResizable(false);
			stage_new.centerOnScreen();
			
			if (!ScreenUtils.getInstance().isFXMLWindowSizeOk(stage_new))
			{
				boolean b_res = dialogCreator.showConfirmDialog("Attenzione",
						"La finestra che si sta per aprire risulta\n" +
								"essere di dimensioni maggiori a quelle del proprio schermo.\n" +
								"Vuoi procedere lo stesso?",
						"", "Si", "No");
				
				if (!b_res)
					return;
			}
			
			stage_new.showAndWait();
			
			int id_ddt = sel_row.getIdDDT();
			
			controlloDDTSing = ControlloDDTSing.getInstance(true);
			jt_ddt_spec.getItems().clear();
			jt_ddt_view.getItems().clear();
			jtDDTMouseClick(event);
			applicaFiltriBtnClick(event);
			
			for (ControlloDDTListTRow c : jt_ddt_view.getItems())
				if (c.getIdDDT() == id_ddt)
				{
					jt_ddt_view.getSelectionModel().select(c);
					jtDDTMouseClick(event);
					
					return;
				}
		}
		catch (IOException ex)
		{
			ex.printStackTrace();
			CustomLogger.getInstance("CucinaColoriGestione").addIOExceptionLog(ex,"");
		}
	}
}