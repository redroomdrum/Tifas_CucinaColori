package schede;

import cucinacolorigestione.CucinaColoriGestione;
import device.utils.CustomLogger;
import device.utils.ScreenUtils;
import fornitore.beans.Fornitore;
import info_prod.InfoProdottiController;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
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
import jfx_table_row.DocumentiProdottiTRow;
import metodiFX.utils.AutoCompleteCBoxListener;
import metodiFX.utils.DateFunction;
import metodiFX.utils.DialogCreator;
import schede.beans.ProdottoScheda;
import sing.FornitoreSing;
import sing.MSDS_Sing;

import java.io.IOException;
import java.net.URL;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.ResourceBundle;

public class DocumentiProdottiController implements Initializable
{
	private final DialogCreator dialogCreator = DialogCreator.getInstance();
	private final DateFunction dateFunction = DateFunction.getInstance();
	private final MSDS_Sing sing = MSDS_Sing.getInstance(false);
	private ArrayList<ProdottoScheda> al_schede = new ArrayList<>();
	
	@FXML
	private ComboBox<String> jcb_fornitore;
	@FXML
	private CheckBox jcheck_colorante;
	@FXML
	private CheckBox jcheck_ottico;
	@FXML
	private CheckBox jcheck_prodotto;
	@FXML
	private CheckBox jcheck_manutenzione;
	@FXML
	private DatePicker jdc_versione_data;
	@FXML
	private CheckBox jcheck_no_pres;
	@FXML
	private Button jb_applica;
	@FXML
	private TableView<DocumentiProdottiTRow> jt_dati_view;
	@FXML
	private TableColumn<DocumentiProdottiTRow, String> colCodice;
	@FXML
	private TableColumn<DocumentiProdottiTRow, String> colNome;
	@FXML
	private TableColumn<DocumentiProdottiTRow, String> colFornitore;
	@FXML
	private TableColumn<DocumentiProdottiTRow, String> colTipo;
	@FXML
	private TableColumn<DocumentiProdottiTRow, String> colMSDSVer;
	@FXML
	private TableColumn<DocumentiProdottiTRow, String> colMSDSData;
	@FXML
	private TableColumn<DocumentiProdottiTRow, Boolean> colMSDS;
	@FXML
	private TableColumn<DocumentiProdottiTRow, Boolean> colST;
	
	@Override
	public void initialize(URL url, ResourceBundle rb)
	{
		initCBoxFornitore();
		initTableViewData();
		al_schede = sing.getSchede();
		fillTable(filtra());
	}
	
	private void initCBoxFornitore()
	{
		jcb_fornitore.getItems().clear();
		jcb_fornitore.getItems().add("");
		
		ArrayList<String> al_fornitori = new ArrayList<>();
		
		for (Fornitore fornitore : FornitoreSing.getInstance(false).getListaFornitori())
			if (!al_fornitori.contains(fornitore.getNome()))
				al_fornitori.add(fornitore.getNome());
		
		Collections.sort(al_fornitori);
		
		for (String s : al_fornitori)
			jcb_fornitore.getItems().add(s);
		
		new AutoCompleteCBoxListener(jcb_fornitore);
	}
	
	private void initTableViewData()
	{
		jt_dati_view.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);
		jt_dati_view.getItems().clear();
		
		colCodice.setCellValueFactory(new PropertyValueFactory<>("codice"));
		colNome.setCellValueFactory(new PropertyValueFactory<>("nome"));
		colFornitore.setCellValueFactory(new PropertyValueFactory<>("fornitore"));
		colTipo.setCellValueFactory(new PropertyValueFactory<>("tipo"));
		colMSDSVer.setCellValueFactory(new PropertyValueFactory<>("verMSDS"));
		colMSDSData.setCellValueFactory(new PropertyValueFactory<>("dataMSDS"));
		colMSDS.setCellFactory(column -> new CheckBoxTableCell<>());
		colMSDS.setCellValueFactory(cellData ->
		{
			DocumentiProdottiTRow cellValue = cellData.getValue();
			SimpleBooleanProperty property = cellValue.getMsdsPresente();
			
			property.addListener((observable, oldValue, newValue) -> cellValue.setMsdsPresente(new SimpleBooleanProperty(newValue)));
			
			return property;
		});
		colST.setCellFactory(column -> new CheckBoxTableCell<>());
		colST.setCellValueFactory(cellData ->
		{
			DocumentiProdottiTRow cellValue = cellData.getValue();
			SimpleBooleanProperty property = cellValue.getStPresente();
			
			property.addListener((observable, oldValue, newValue) -> cellValue.setStPresente(new SimpleBooleanProperty(newValue)));
			
			return property;
		});
	}
	
	@FXML
	private void schedeNoPresStateChanged(ActionEvent event)
	{
		if (jcheck_no_pres.isSelected())
		{
			jdc_versione_data.setValue(null);
			jdc_versione_data.setDisable(true);
		}
		else
			jdc_versione_data.setDisable(false);
	}
	
	@FXML
	private void applicaFiltriBtnClick(MouseEvent event)
	{
		fillTable(filtra());
	}
	
	@FXML
	private void jtDatiViewMouseClick(MouseEvent event)
	{
		DocumentiProdottiTRow sel_row = jt_dati_view.getSelectionModel().getSelectedItem();
		
		if (sel_row == null)
			return;
		
		boolean b_res = dialogCreator.showConfirmDialog("",
				"Vuoi visualizzare le informazioni del prodotto selezionato?",
				"",
				"Si",
				"No");
		
		if (b_res)
		{
			try
			{
				FXMLLoader loader = new FXMLLoader(CucinaColoriGestione.class.getResource("InfoProdotti.fxml"));
				Parent root = loader.load();
				InfoProdottiController controller = loader.getController();
				
				controller.initView(sel_row.getCodice(), sel_row.getFornitore(), null);
				
				Scene scene = new Scene(root);
				Stage stage_new = new Stage();
				
				stage_new.setScene(scene);
				stage_new.setResizable(false);
				stage_new.centerOnScreen();
				
				if (!ScreenUtils.getInstance().isFXMLWindowSizeOk(stage_new))
				{
					boolean b_res_finestra = dialogCreator.showConfirmDialog("Attenzione",
							"La finestra che si sta per aprire risulta\n" +
									"essere di dimensioni maggiori a quelle del proprio schermo.\n" +
									"Vuoi procedere lo stesso?",
							"", "Si", "No");
					
					if (!b_res_finestra)
						return;
				}
				
				stage_new.show();
			}
			catch (IOException ex)
			{
				ex.printStackTrace();
				CustomLogger.getInstance("CucinaColoriGestione").addIOExceptionLog(ex,"");
			}
		}
	}
	
	private void fillTable(ArrayList<ProdottoScheda> al_dati)
	{
		jt_dati_view.getItems().clear();
		
		ArrayList<DocumentiProdottiTRow> al_data = new ArrayList<>();
		
		for (ProdottoScheda ps : al_dati)
		{
			DocumentiProdottiTRow dtr = new DocumentiProdottiTRow();
			
			dtr.setCodice(ps.getCodice());
			dtr.setNome(ps.getNome());
			dtr.setFornitore(ps.getFornitore());
			dtr.setTipo(ps.getTipo());
			
			if (ps.getVersione() != null)
				dtr.setVerMSDS(ps.getVersione());
			
			if (ps.getData() != null)
				dtr.setDataMSDS(dateFunction.localDate2String(ps.getData(), "yyyy-MM-dd"));
			
			dtr.setMsdsPresente(new SimpleBooleanProperty(ps.hasSicurezza()));
			
			if (ps.getTipo().equals("prodotto"))
				dtr.setStPresente(new SimpleBooleanProperty(ps.hasTecnica()));
			
			al_data.add(dtr);
		}
		
		ObservableList<DocumentiProdottiTRow> data = FXCollections.observableArrayList(al_data);
		
		jt_dati_view.setItems(data);
	}
	
	private ArrayList<ProdottoScheda> filtra()
	{
		ArrayList<ProdottoScheda> al_out = new ArrayList<>();
		String fornitore = jcb_fornitore.getSelectionModel().getSelectedItem() == null ?
				"" : jcb_fornitore.getSelectionModel().getSelectedItem();
		LocalDate d_max_ver = jdc_versione_data.getValue();
		boolean b_solo_schede_no_pres = jcheck_no_pres.isSelected();
		boolean b_colorante = jcheck_colorante.isSelected();
		boolean b_ottico = jcheck_ottico.isSelected();
		boolean b_prodotto = jcheck_prodotto.isSelected();
		boolean b_manutenzione = jcheck_manutenzione.isSelected();
		ArrayList<String> al_tipi_prod_ok = new ArrayList<>();
		
		if (b_colorante)
			al_tipi_prod_ok.add("colorante");
		
		if (b_ottico)
			al_tipi_prod_ok.add("ottico");
		
		if (b_prodotto)
			al_tipi_prod_ok.add("prodotto");
		
		if (b_manutenzione)
			al_tipi_prod_ok.add("manutenzione");
		
		for (ProdottoScheda ps : al_schede)
		{
			if (!fornitore.isEmpty())
				if (!ps.getFornitore().equals(fornitore))
					continue;
			
			if (!al_tipi_prod_ok.contains(ps.getTipo()))
				continue;
			
			if (b_solo_schede_no_pres)
			{
				if (ps.getTipo().equals("prodotto"))
				{
					if (ps.hasSicurezza() && ps.hasTecnica())
						continue;
				}
				else
				{
					if (ps.hasSicurezza())
						continue;
				}
			}
			
			if (d_max_ver != null)
			{
				if (ps.getData() == null)
					continue;
				
				if (ps.getData().isAfter(d_max_ver))
					continue;
			}
			
			al_out.add(ps);
		}
		
		return al_out;
	}
}