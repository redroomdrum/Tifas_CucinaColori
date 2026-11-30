package normative;

import cucinacolorigestione.CucinaColoriGestione;
import info_prod.InfoProdottiController;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;
import javafx.util.Callback;
import jfx_table_row.NormativaProdottoTRow;
import jfx_table_row.OrdineCreaRicercaTRow;
import metodiFX.utils.DialogCreator;
import my.metodi.ConnessionePG;
import my.metodi.SwitchDB;
import network.NetLogger;
import network.beans.LogType;
import normative.beans.ProdottiReqDati;
import sing.FornitoreSing;

import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Hashtable;
import java.util.ResourceBundle;
import java.util.Vector;

public class ShowNormativaProdottoController implements Initializable
{
	private final String dbTifas = SwitchDB.getIstance().getDbTifas();
	private final ArrayList<ProdottiReqDati> al_pr_req = new ArrayList<>();
	private String codice_prodotto = "";
	private String codice_fornitore = "";
	private boolean stayOpen = false;
	
	@FXML
	private TableView<NormativaProdottoTRow> jt_view;
	@FXML
	private TableColumn<NormativaProdottoTRow, String> colNormativa;
	@FXML
	private TableColumn<NormativaProdottoTRow, String> colAnno;
	@FXML
	private TableColumn<NormativaProdottoTRow, String> colVersione;
	@FXML
	private TableColumn<NormativaProdottoTRow, String> colClasse;
	@FXML
	private TableColumn<NormativaProdottoTRow, String> colConform;
	@FXML
	private TableColumn<NormativaProdottoTRow, String> colCommenti;
	@FXML
	private TableColumn<NormativaProdottoTRow, Boolean> colEsito;



	@FXML
	private Button jb_aggiungi;
	@FXML
	private Button jb_modifica;
	@FXML
	private Button jb_elimina;


	@Override
	public void initialize(URL url, ResourceBundle rb) { }
	
	public void initView(String codice_prodotto, String codice_fornitore)
	{
		this.codice_prodotto = codice_prodotto;
		this.codice_fornitore = codice_fornitore;
		
		initTable();
		
		stayOpen = getDati();
		
		if (stayOpen)
			insertDatiInTable();


	}

	@FXML
	private void jbAggiungiClick(MouseEvent event)
	{

		try
		{
			FXMLLoader loader = new FXMLLoader(CucinaColoriGestione.class.getResource("NormaModifica.fxml"));
			Parent root = loader.load();
			NormaModificaController controller = loader.getController();
			controller.initView(this.codice_prodotto, this.codice_fornitore, null, this);


			Scene scene = new Scene(root);
			Stage stage_new = new Stage();

			stage_new.setScene(scene);
			stage_new.setResizable(false);
			stage_new.centerOnScreen();
			stage_new.centerOnScreen();
			stage_new.show();

			this.aggiornaDatiTabella();
		}
		catch (IOException ex)
		{
			ex.printStackTrace();
		}
	}

	@FXML
	private void jbModificaClick(MouseEvent event)
	{

		try
		{

			NormativaProdottoTRow selectedItem = jt_view.getSelectionModel().getSelectedItem();

			if (selectedItem == null)
				return;

			FXMLLoader loader = new FXMLLoader(CucinaColoriGestione.class.getResource("NormaModifica.fxml"));
			Parent root = loader.load();
			NormaModificaController controller = loader.getController();
			controller.initView(this.codice_prodotto, this.codice_fornitore, selectedItem, this);


			Scene scene = new Scene(root);
			Stage stage_new = new Stage();

			stage_new.setScene(scene);
			stage_new.setResizable(false);
			stage_new.centerOnScreen();
			stage_new.centerOnScreen();
			stage_new.show();

			this.aggiornaDatiTabella();
		}
		catch (IOException ex)
		{
			ex.printStackTrace();
		}
	}

	public void aggiornaDatiTabella() {

		stayOpen = getDati();

		insertDatiInTable();


	}




	@FXML
	private void jbEliminaClick(MouseEvent event)
	{

		NormativaProdottoTRow selectedItem = jt_view.getSelectionModel().getSelectedItem();

		if (selectedItem == null)
			return;

		Boolean b_res = DialogCreator.showConfirmDialog("Conferma eliminazione",
				"Sei sicuro di voler eliminare la norma " + selectedItem.getNormativa() + " associata al prodotto?", "",
				"Si", "No");

		if (b_res == null || !b_res)
			return;


		try
		{

			String query =	" DELETE FROM public.prodotti2controllo_icea  WHERE  normativa = '" +  selectedItem.getNormativa() + "' and codice_prodotto ='" + this.codice_prodotto + "' and codice_fornitore = '" + this.codice_fornitore + "'";

			ConnessionePG con = new ConnessionePG(dbTifas);

			con.update(query);
			con.close();


		}
		catch (SQLException e)
		{
			e.printStackTrace();


		}

		this.aggiornaDatiTabella();

	}


	public boolean hasToStayOpen()
	{
		return stayOpen;
	}
	
	private void initTable()
	{
		jt_view.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);
		jt_view.getItems().clear();
		
		colNormativa.setCellValueFactory(new PropertyValueFactory<>("normativa"));
		colAnno.setCellValueFactory(new PropertyValueFactory<>("anno"));
		colVersione.setCellValueFactory(new PropertyValueFactory<>("versione"));
		colClasse.setCellValueFactory(new PropertyValueFactory<>("classe"));
		colConform.setCellValueFactory(new PropertyValueFactory<>("conformita"));
		colCommenti.setCellValueFactory(new PropertyValueFactory<>("commenti"));
		colEsito.setCellValueFactory(new PropertyValueFactory<NormativaProdottoTRow,Boolean>("check"));
		colEsito.setCellFactory(booleanCellFactory);
	}
	
	private boolean getDati()
	{

		al_pr_req.clear();

		boolean out = false;
		String s_sql_select = ""
				+ "SELECT pci.esito_boolean,   pci.normativa, pci.data, pci.versione,  pci.esito_text,  pci.esito_boolean, pci.commenti, pci.sap_codice "
				+ "FROM prodotti2controllo_icea pci "
				+ "WHERE pci.codice_prodotto = '" + codice_prodotto
				+ "' AND pci.codice_fornitore = '" + codice_fornitore + "' order by pci.normativa";
		
		try
		{
			ConnessionePG con = new my.metodi.ConnessionePG(dbTifas);
			Vector<Hashtable<String, String>> v_res = con.getResult(s_sql_select);
			con.close();
			
			int i_last_insert_index = -1;
			
			if (!v_res.isEmpty())
			{
				out = true;
				
				for (int i = 0; i < v_res.size(); i++)
				{
					Hashtable<String, String> ht = v_res.get(i);
					String s_normativa = ht.get("pci.normativa");
					String s_anno = ht.get("pci.data") != null ? ht.get("pci.data") : "";
					String s_versione = ht.get("pci.versione") != null ? ht.get("pci.versione") : "";
					String s_testoVal = ht.get("pci.esito_text") != null ? ht.get("pci.esito_text") : "";
					String s_valoreOpz = ht.get("popz.valore");
					String s_val_id = ht.get("pval.id");

					String s_esito_boolean = ht.get("pci.esito_boolean");
					String s_sap_codice = ht.get("pci.sap_codice");
					String s_commenti = ht.get("pci.commenti");


						ProdottiReqDati prd_temp = new ProdottiReqDati();
						
						if (s_valoreOpz != null)
							prd_temp.addValoreOpz(s_valoreOpz);

						prd_temp.setAttiva(true);
						prd_temp.setAnno(s_anno);
						prd_temp.setNormativa(s_normativa);
						prd_temp.setTestoVal(s_testoVal);
						prd_temp.setCommenti(s_commenti);

						if (s_val_id != null)
							prd_temp.setValId(Integer.parseInt(s_val_id));

						prd_temp.setVersione(s_versione);
						prd_temp.setEsito_boolean(s_esito_boolean.trim().equals("t"));
						prd_temp.setSap_codice (s_sap_codice);



						al_pr_req.add(prd_temp);




				}
			}
		}
		catch (SQLException ex)
		{
			ex.printStackTrace();
			NetLogger.getInstance().addLogString("Errore nel metodo getDati in ShowNormativaProdottoController");
			NetLogger.getInstance().addExceptionLogString(LogType.SQL_EXC, ex, s_sql_select);
		}
		
		return out;
	}
	
	private void insertDatiInTable()
	{

		jt_view.getItems().clear();

		for (ProdottiReqDati prd : al_pr_req)
		{
			NormativaProdottoTRow row = new NormativaProdottoTRow();
			
			row.setIdNormativa(prd.getIdNormativa());
			row.setAttiva(prd.isAttiva());
			row.setCheck(prd.getEsito_boolean());
			row.setSap_codice(prd.getSap_codice());
			row.setCommenti(prd.getCommenti());

			if (!isElementPresent("norm", prd.getNormativa()))
				row.setNormativa(prd.getNormativa());
			
			if (!isElementPresent("anno", prd.getAnno()))
				row.setAnno(prd.getAnno());
			
			if (!isElementPresent("ver", prd.getVersione()))
				row.setVersione(prd.getVersione());
			
			row.setClasse(prd.getValoreClasse());
			
			if (!prd.getValoreVal().isEmpty() && !prd.getTestoVal().isEmpty())
				row.setConformita(prd.getValoreVal() + " - " + prd.getTestoVal());
			else if (!prd.getValoreVal().isEmpty())
				row.setConformita(prd.getValoreVal());
			else if (!prd.getTestoVal().isEmpty())
				row.setConformita(prd.getTestoVal());

			
			jt_view.getItems().add(row);
		}
	}
	
	private boolean isElementPresent(String nome, String val)
	{
		if (!jt_view.getItems().isEmpty())
			for (int i = 0; i < jt_view.getItems().size(); i++)
			{
				NormativaProdottoTRow row = jt_view.getItems().get(i);
				
				switch (nome)
				{
					case "norm":
						if (row.getNormativa().equals(val))
							return true;
						break;
					case "anno":
						if (row.getAnno().equals(val))
							return true;
						break;
					case "ver":
						if (row.getVersione().equals(val))
							return true;
						break;
					default:
						return false;
				}
			}
		
		return false;
	}



	Callback<TableColumn<NormativaProdottoTRow, Boolean>, TableCell<NormativaProdottoTRow, Boolean>> booleanCellFactory =
			new Callback<TableColumn<NormativaProdottoTRow, Boolean>, TableCell<NormativaProdottoTRow, Boolean>>() {
				@Override
				public TableCell<NormativaProdottoTRow, Boolean> call(TableColumn<NormativaProdottoTRow, Boolean> p) {
					return new ShowNormativaProdottoController.BooleanCell();
				}
			};


	class BooleanCell extends TableCell<NormativaProdottoTRow, Boolean> {
		private CheckBox checkBox;
		public BooleanCell() {
			checkBox = new CheckBox();
			checkBox.setDisable(true);
			checkBox.selectedProperty().addListener(new ChangeListener<Boolean>() {
				public void changed(ObservableValue<? extends Boolean> observable, Boolean oldValue, Boolean newValue) {
					if(isEditing())
						commitEdit(newValue == null ? false : newValue);
				}
			});
			this.setGraphic(checkBox);
			this.setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
			this.setEditable(true);
		}
		@Override
		public void startEdit() {
			super.startEdit();
			if (isEmpty()) {
				return;
			}
			checkBox.setDisable(false);
			checkBox.requestFocus();
		}
		@Override
		public void cancelEdit() {
			super.cancelEdit();
			checkBox.setDisable(true);
		}
		public void commitEdit(Boolean value) {
			super.commitEdit(value);
			checkBox.setDisable(true);
		}
		@Override
		public void updateItem(Boolean item, boolean empty) {
			super.updateItem(item, empty);
			if (!isEmpty() && checkBox != null) {
				checkBox.setSelected(item);
			}
		}
	}
}