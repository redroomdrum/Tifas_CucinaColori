package info_prod;

import adr.ADR_SetDatiController;
import adr.beans.ADR_Classi;
import adr.beans.ADR_Imballaggio;
import adr.beans.ADR_Trasporto;
import cucinacolorigestione.*;
import cucinacolorigestione.beans.Prodotto;
import frasi_rischio.FR_ShowController;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.util.Callback;
import jfx_table_row.NormativaProdottoTRow;
import jfx_table_row.OrdineCreaRicercaTRow;
import metodiFX.login.beans.UserData;
import metodiFX.login.singleton.UserSing;
import metodiFX.utils.DialogCreator;
import my.beans.MSSQL_TableData;
import my.metodi.*;
import my.singleton.SingSapMSSQL;
import network.NetLogger;
import network.beans.LogType;
import normative.ShowNormativaProdottoController;
import schede.MSDS_SetiDatiController;
import sing.FornitoreSing;
import sing.ListaProdottiSing;
import sing.SingADR;
import utils.CustomDialogCreator;
import utils.NetworkShare;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.BasicFileAttributes;
import java.nio.file.attribute.FileTime;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.*;

public class InfoProdottiController implements Initializable
{
	private final ListaProdottiSing lp = ListaProdottiSing.getInstance();
	private final String dbTifas = SwitchDB.getIstance().getDbTifas();
	private final String dbLab = SwitchDB.getIstance().getDbLab();
	public  static final String path_sicurezza = "\\\\192.168.1.5\\Schede\\SCHEDE DI SICUREZZA\\";
	public  static final String path_tecnica = "\\\\192.168.1.5\\Schede\\SCHEDE TECNICHE\\";
	private final MachineConfig mc = MachineConfig.getInstanceData();
	private final SingADR adr_sing = SingADR.getInstance(false);
	private final UserData utente = UserSing.getInstance(false, "").getUtenteLoggato();
	private final Metodi met = new Metodi();
	private final NetLogger netLogger = NetLogger.getInstance();
	private Integer copyType = null;
	private TreeMap<String, String> tm_prod_copia = null;
	private final static SingSapMSSQL singSap = SingSapMSSQL.getInstance();
	
	@FXML
	private TextField jtf_prodotto;
	@FXML
	private CheckBox jchek_uso;
	@FXML
	private TableView<OrdineCreaRicercaTRow> jt_ricerca;
	@FXML
	private TableColumn<OrdineCreaRicercaTRow, String> colCodice;
	@FXML
	private TableColumn<OrdineCreaRicercaTRow, String> colNome;
	@FXML
	private TableColumn<OrdineCreaRicercaTRow, String> colFornitore;
	@FXML

	private TableColumn<OrdineCreaRicercaTRow, Boolean> colInUso;
	private TableColumn<OrdineCreaRicercaTRow, String> colAttivoFornitore; //MG : modifica archivio_prodotti2fornitore

	@FXML
	private Label jl_codice;
	@FXML
	private Label jl_nome;
	@FXML
	private Label jl_fornitore;
	@FXML
	private Label jl_tipologia;
	@FXML
	private Label jl_msds;
	@FXML
	private Label jl_prezzo;
	@FXML
	private Label jl_qta_ordine;
	@FXML
	private Label jl_adr_classe;
	@FXML
	private Label jl_adr_trasporto;
	@FXML
	private Label jl_adr_imballaggio;
	@FXML
	private Label jl_adr_onu;
	@FXML
	private Label jl_stato_utilizzo;
	@FXML
	private Pane paneMSDS;
	@FXML
	private ImageView jb_load_msds;
	@FXML
	private ImageView jb_view_msds;
	@FXML
	private Pane paneST;
	@FXML
	private ImageView jb_load_st;
	@FXML
	private ImageView jb_view_st;
	@FXML
	private Button jb_normative;
	@FXML
	private Button jb_pericoli;
	@FXML
	private TextArea jta_ctw;
	@FXML
	private Button jb_etichetta_campione;
	@FXML
	private Button jb_etichetta;
	@FXML
	private Button jb_foglio_cis;
	@FXML
	private Button jb_etichetta_man;
	@FXML
	private Button jb_copia_prodotto;
	@FXML
	private Button jb_storico_aperture;
	@FXML
	private Button jb_edit_prod;
	@FXML
	private Button jb_abilita_disabilita_prod;
	private Button jb_disabilita; //MG : modifica archivio_prodotti2fornitore
	@FXML
	private Button jb_abilita; //MG : modifica archivio_prodotti2fornitore
	@FXML
	private Label jl_quarantena;
	@FXML
	private Label jl_zhdc;



	//@FXML
	//private TableView<NormativaProdottoTRow> jt_norme;
	@FXML
	private TableColumn<NormativaProdottoTRow, String> colNormativa;
	@FXML
	private TableColumn<NormativaProdottoTRow, String> colAnno;
	@FXML
	private TableColumn<NormativaProdottoTRow, String> colVersione;
	@FXML
	private TableColumn<NormativaProdottoTRow, Boolean> colCheckBox;

	@Override
	public void initialize(URL url, ResourceBundle rb) { }
	
	public void initView(String codice, String fornitore, Integer copyType)
	{
		initTableRicerca();
		this.copyType = copyType;
		
		paneMSDS.setVisible(false);
		paneST.setVisible(false);
		setPermessi();
		
		if (codice != null && fornitore != null)
			setProdottoSel(codice, fornitore);
		
		jb_edit_prod.setVisible(false);
		jb_disabilita.setVisible(false); //MG : modifica archivio_prodotti2fornitore
		jb_abilita.setVisible(false); //MG : modifica archivio_prodotti2fornitore
		jb_disabilita.setDisable(true); //MG : modifica archivio_prodotti2fornitore
		jb_abilita.setDisable(true); //MG : modifica archivio_prodotti2fornitore
		jb_storico_aperture.setVisible(false);
		jb_abilita_disabilita_prod.setVisible(false);
		jb_copia_prodotto.setVisible(copyType != null);
		
		if (copyType != null && copyType == 2)
			jb_copia_prodotto.setText("Seleziona prodotto");
		
		jb_normative.setDisable(true);
		jb_pericoli.setDisable(true);
		jb_etichetta.setDisable(true);
		jb_etichetta_campione.setDisable(true);
		jb_foglio_cis.setDisable(true);
		jb_etichetta_man.setDisable(true);
		jb_abilita_disabilita_prod.setDisable(true);
	}
	
	private void setProdottoSel(String codice, String fornitore)
	{
		jtf_prodotto.setText(codice);
		
		ricercaColorante(jtf_prodotto.getText().toUpperCase());
		
		clear();
		
		if (!jt_ricerca.getItems().isEmpty())
		{
			for (OrdineCreaRicercaTRow row : jt_ricerca.getItems())
				if (row.getFornitore().equals(fornitore))
				{
					jt_ricerca.getSelectionModel().select(row);
					
					break;
				}
			
			coloranteRicercaClick(null);
		}
	}
	
	private void setPermessi()
	{
		switch (utente.getIdGruppo())
		{
			case 0:
			case 2:
				jb_load_msds.setVisible(false);
				jb_load_st.setVisible(false);
				jb_copia_prodotto.setVisible(false);
				jb_storico_aperture.setVisible(false);
				jb_edit_prod.setVisible(false);
				jb_disabilita.setVisible(false); //MG : modifica archivio_prodotti2fornitore
				jb_abilita.setVisible(false); //MG : modifica archivio_prodotti2fornitore
				jb_etichetta_man.setVisible(false);
				jb_etichetta.setVisible(false);
				jb_etichetta_campione.setVisible(false);
				jb_foglio_cis.setVisible(false);
				jb_abilita_disabilita_prod.setVisible(false);
				jl_msds.setOnMouseClicked(null);
				jl_prezzo.setOnMouseClicked(null);
				jl_qta_ordine.setOnMouseClicked(null);
				jl_adr_classe.setOnMouseClicked(null);
				jl_adr_imballaggio.setOnMouseClicked(null);
				jl_adr_trasporto.setOnMouseClicked(null);
				jl_adr_onu.setOnMouseClicked(null);
				jl_stato_utilizzo.setOnMouseClicked(null);
				jl_quarantena.setOnMouseClicked(null);
				jl_zhdc.setOnMouseClicked(null);
				break;
			case 1:
			case 3:
			case 5:
				jb_copia_prodotto.setVisible(false);
				jb_abilita_disabilita_prod.setVisible(false);
				jb_edit_prod.setVisible(false);
				jb_disabilita.setVisible(false); //MG : modifica archivio_prodotti2fornitore
				jb_abilita.setVisible(false); //MG : modifica archivio_prodotti2fornitore
				jb_etichetta_man.setVisible(false);
				jb_etichetta.setVisible(false);
				jb_etichetta_campione.setVisible(false);
				jb_foglio_cis.setVisible(false);
				jl_prezzo.setOnMouseClicked(null);
				break;
			case 6:
				jb_copia_prodotto.setVisible(false);
				jb_edit_prod.setVisible(false);
				jb_disabilita.setVisible(false); //MG : modifica archivio_prodotti2fornitore
				jb_abilita.setVisible(false); //MG : modifica archivio_prodotti2fornitore
				jb_etichetta_man.setVisible(false);
				jb_etichetta.setVisible(false);
				jb_etichetta_campione.setVisible(false);
				jb_foglio_cis.setVisible(false);
				jb_abilita_disabilita_prod.setVisible(false);
				jl_prezzo.setOnMouseClicked(null);
				jl_qta_ordine.setOnMouseClicked(null);
				jl_stato_utilizzo.setOnMouseClicked(null);
				jl_quarantena.setOnMouseClicked(null);
				jl_zhdc.setOnMouseClicked(null);
				break;
			case 7:
				jb_etichetta_man.setVisible(false);
				jb_etichetta.setVisible(false);
				jb_etichetta_campione.setVisible(false);
				jb_foglio_cis.setVisible(false);
				jb_abilita_disabilita_prod.setVisible(false);
				break;
			case 8:
				jb_copia_prodotto.setVisible(false);
				jb_edit_prod.setVisible(false);
				jb_abilita_disabilita_prod.setVisible(false);

				jb_disabilita.setVisible(false); //MG : modifica archivio_prodotti2fornitore
				jb_abilita.setVisible(false); //MG : modifica archivio_prodotti2fornitore
				jl_prezzo.setOnMouseClicked(null);
				break;
			case 9:
				jb_copia_prodotto.setVisible(false);
				jb_edit_prod.setVisible(false);
				jb_disabilita.setVisible(false); //MG : modifica archivio_prodotti2fornitore
				jb_abilita.setVisible(false); //MG : modifica archivio_prodotti2fornitore
				jb_load_msds.setVisible(false);
				jb_load_st.setVisible(false);
				jb_abilita_disabilita_prod.setVisible(false);
				jl_prezzo.setOnMouseClicked(null);
				break;
			default:
				break;
		}
	}
	
	private void initTableRicerca()
	{
		jt_ricerca.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);
		jt_ricerca.getItems().clear();

		//jt_norme.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);
		//jt_norme.getItems().clear();

		colCodice.setCellValueFactory(new PropertyValueFactory<>("codice"));
		colNome.setCellValueFactory(new PropertyValueFactory<>("nome"));
		colFornitore.setCellValueFactory(new PropertyValueFactory<>("fornitore"));

		colInUso.setCellValueFactory(new PropertyValueFactory<>("InUso"));
		colInUso.setCellFactory(booleanCellFactory);


		//colCheckBox.setCellValueFactory(new PropertyValueFactory<>("check"));

		//colCheckBox.setCellValueFactory(new PropertyValueFactory<NormativaProdottoTRow,Boolean>("check"));
		//colCheckBox.setCellFactory(booleanCellFactory);

		//colNormativa.setCellValueFactory(new PropertyValueFactory<>("normativa"));

		//colCheckBox.setCellValueFactory(new PropertyValueFactory<>("check"));

		//colCheckBox.setCellValueFactory(new PropertyValueFactory<NormativaProdottoTRow,Boolean>("check"));
		//colCheckBox.setCellFactory(booleanCellFactory);

		colAttivoFornitore.setCellValueFactory(new PropertyValueFactory<>("abilitatoFornitore")); //MG : modifica archivio_prodotti2fornitore

	}
	
	@FXML
	private void jtfProdottoKeyReleased(KeyEvent event)
	{
		ricercaColorante(jtf_prodotto.getText().trim());
		clear();
	}
	
	public void clear()
	{
		jta_ctw.setText("");
		jl_tipologia.setText("Tipologia:");
		jl_prezzo.setText("Prezzo:");
		jl_msds.setText("Scheda di sicurezza:");
		jl_codice.setText("Codice:");
		jl_nome.setText("Nome:");
		jl_fornitore.setText("Fornitore:");
		jl_qta_ordine.setText("Quantità ordine (Kg):");
		jl_adr_classe.setText("ADR classe:");
		jl_adr_trasporto.setText("ADR trasporto:");
		jl_adr_imballaggio.setText("ADR gruppo di imballaggio:");
		jl_adr_onu.setText("Numero ONU:");
		jl_stato_utilizzo.setText("Stato utilizzo:");
		paneMSDS.setVisible(false);
		paneST.setVisible(false);
		jb_storico_aperture.setVisible(false);
		
		setPermessi();
		
		paneMSDS.setVisible(false);
		paneST.setVisible(false);
		setPermessi();
		jb_edit_prod.setVisible(false);
		jb_disabilita.setVisible(false); //MG : modifica archivio_prodotti2fornitore
		jb_abilita.setVisible(false); //MG : modifica archivio_prodotti2fornitore
		jb_disabilita.setDisable(true); //MG : modifica archivio_prodotti2fornitore
		jb_abilita.setDisable(true); //MG : modifica archivio_prodotti2fornitore
		jb_storico_aperture.setVisible(false);
		
		jb_copia_prodotto.setVisible(copyType != null);
		jb_normative.setDisable(true);
		jb_pericoli.setDisable(true);
		jb_etichetta.setDisable(true);
		jb_etichetta_campione.setDisable(true);
		jb_foglio_cis.setDisable(true);
		jb_etichetta_man.setDisable(true);
		jb_abilita_disabilita_prod.setDisable(true);
	}
	
	@FXML
	private void usoStateChange(ActionEvent event)
	{
		ricercaColorante(jtf_prodotto.getText().trim());
	}
	
	@FXML
	private void coloranteRicercaClick(MouseEvent event)
	{
		clear();
		selColorante();
	}
	
	@FXML
	private void msdsClick(MouseEvent event)
	{
		OrdineCreaRicercaTRow sel_row = jt_ricerca.getSelectionModel().getSelectedItem();
		
		if (sel_row == null)
			return;
		
		try
		{
			FXMLLoader loader = new FXMLLoader(CucinaColoriGestione.class.getResource("MSDS_SetiDati.fxml"));
			Parent root = loader.load();
			MSDS_SetiDatiController controller = loader.getController();
			
			controller.initView(sel_row.getCodice(),
					FornitoreSing.getInstance(false).getFornitoreByNome(sel_row.getFornitore()).getCodice());
			
			Scene scene = new Scene(root);
			Stage stage_new = new Stage();
			
			stage_new.setScene(scene);
			stage_new.setResizable(false);
			stage_new.centerOnScreen();
			stage_new.showAndWait();
		}
		catch (IOException ex)
		{
			ex.printStackTrace();
			netLogger.addLogString("Errore nel metodo msdsClick in InfoProdottiController");
			netLogger.addExceptionLogString(LogType.IO_EXC, ex, "MSDS_SetiDati.fxml");
		}
		
		selColorante();
	}
	
	@FXML
	private void prezzoClick(MouseEvent event)
	{
		OrdineCreaRicercaTRow sel_row = jt_ricerca.getSelectionModel().getSelectedItem();
		
		if (sel_row == null)
			return;
		
		try
		{
			FXMLLoader loader = new FXMLLoader(CucinaColoriGestione.class.getResource("StoricoPrezzi.fxml"));
			Parent root = loader.load();
			StoricoPrezziController controller = loader.getController();
			
			controller.initController(sel_row.getCodice(), sel_row.getFornitore());
			
			Scene scene = new Scene(root);
			Stage stage_new = new Stage();
			
			stage_new.setScene(scene);
			stage_new.setResizable(false);
			stage_new.centerOnScreen();
			stage_new.showAndWait();
		}
		catch (IOException ex)
		{
			ex.printStackTrace();
			netLogger.addLogString("Errore nel metodo prezzoClick in InfoProdottiController");
			netLogger.addExceptionLogString(LogType.IO_EXC, ex, "StoricoPrezzi.fxml");
		}
		
		selColorante();
	}
	
	@FXML
	private void qtaOrdineClick(MouseEvent event)
	{
		OrdineCreaRicercaTRow sel_row = jt_ricerca.getSelectionModel().getSelectedItem();
		
		if (sel_row == null)
			return;
		
		int i_qta = 0;
		String s_qta = DialogCreator.showInputDialog("",
				"Inserisci la quantità dell'ordine (Kg.):", "");
		
		if (s_qta != null && s_qta.length() > 0)
		{
			try
			{
				i_qta = Integer.parseInt(s_qta);
				
				String sql = "UPDATE archivio_prodotti "
						+ " SET qta_ordine_std = " + i_qta
						+ " WHERE codice = '" + sel_row.getCodice() + "'";
				
				try
				{
					ConnessionePG conPG = new ConnessionePG(dbTifas);
					
					conPG.update(sql);
					conPG.close();
					
					selColorante();
				}
				catch (SQLException ex)
				{
					ex.printStackTrace();
					netLogger.addLogString("Errore nel metodo qtaOrdineClick in InfoProdottiController");
					netLogger.addExceptionLogString(LogType.SQL_EXC, ex, sql);
				}
			}
			catch (NumberFormatException ex)
			{
				DialogCreator.showAlertDialog("Attenzione",
						"Il valore usato per impostare la quantità dell'ordine non è valido.",
						"", Alert.AlertType.WARNING);
			}
		}
	}
	
	@FXML
	private void setADRClick(MouseEvent event)
	{
		OrdineCreaRicercaTRow sel_row = jt_ricerca.getSelectionModel().getSelectedItem();
		
		if (sel_row == null)
			return;
		
		try
		{
			FXMLLoader loader = new FXMLLoader(CucinaColoriGestione.class.getResource("ADR_SetDati.fxml"));
			Parent root = loader.load();
			ADR_SetDatiController controller = loader.getController();
			
			controller.initView(sel_row.getCodice(), sel_row.getNome(), sel_row.getFornitore());
			
			Scene scene = new Scene(root);
			Stage stage_new = new Stage();
			
			stage_new.setScene(scene);
			stage_new.setResizable(false);
			stage_new.centerOnScreen();
			stage_new.showAndWait();
		}
		catch (IOException ex)
		{
			ex.printStackTrace();
			netLogger.addLogString("Errore nel metodo setADRClick in InfoProdottiController");
			netLogger.addExceptionLogString(LogType.IO_EXC, ex, "ADR_SetDati.fxml");
		}
		
		selColorante();
	}
	
	@FXML
	private void statoUtilizzoClick(MouseEvent event)
	{
		OrdineCreaRicercaTRow sel_row = jt_ricerca.getSelectionModel().getSelectedItem();
		
		if (sel_row == null)
			return;
		
		Boolean b_res = DialogCreator.showConfirmDialogV2("",
				"Selezione stato di utilizzo",
				"Seleziona lo stato di utilizzo del prodotto",
				"Produzione", "Prova");
		
		if (b_res == null)
			return;
		
		String sql_update = "UPDATE archivio_prodotti "
				+ "SET in_produzione = " + b_res + " "
				+ "WHERE codice = '" + sel_row.getCodice() + "'";
		
		try
		{
			ConnessionePG con = new ConnessionePG(dbTifas);
			
			con.update(sql_update);
			
			con.close();
			
			String azione = "Modifica stato prodotto " + sel_row.getCodice() + " a in produzione = " + b_res;
			
			inserisciLog(azione);
		}
		catch (SQLException ex)
		{
			ex.printStackTrace();
			netLogger.addLogString("Errore nel metodo statoUtilizzoClick in InfoProdottiController");
			netLogger.addExceptionLogString(LogType.SQL_EXC, ex, sql_update);
		}
		
		selColorante();
	}
	
	@FXML
	private void quarantenaClick(MouseEvent mouseEvent)
	{
		OrdineCreaRicercaTRow sel_row = jt_ricerca.getSelectionModel().getSelectedItem();
		
		if (sel_row == null)
			return;
		
		Boolean b_res = DialogCreator.showConfirmDialogV2("",
				"Selezione stato di quarantena",
				"Il prodotto è in quarantena?",
				"Si", "No");
		
		if (b_res == null)
			return;
		
		String sql_update = "UPDATE archivio_prodotti "
				+ "SET in_quarantena = " + b_res + " "
				+ "WHERE codice = '" + sel_row.getCodice() + "'";
		
		try
		{
			ConnessionePG con = new ConnessionePG(dbTifas);
			
			con.update(sql_update);
			con.close();
			
			String azione = "Modifica quarantena prodotto " + sel_row.getCodice() + " a in in_quarantena = " + b_res;
			
			inserisciLog(azione);
		}
		catch (SQLException ex)
		{
			ex.printStackTrace();
			netLogger.addLogString("Errore nel metodo quarantenaClick in InfoProdottiController");
			netLogger.addExceptionLogString(LogType.SQL_EXC, ex, sql_update);
		}
		
		selColorante();
	}
	
	@FXML
	private void zdhcClick(MouseEvent mouseEvent)
	{

	}
	
	private File loadFile()
	{
		FileChooser fileChooser = new FileChooser();
		
		fileChooser.setInitialDirectory(new File("C:\\Users\\" + System.getProperty("user.name") + "\\Desktop"));
		fileChooser.getExtensionFilters().addAll(new FileChooser.ExtensionFilter("File PDF", "*.pdf"));
		
		return fileChooser.showOpenDialog(null);
	}
	
	@FXML
	private void loadMSDSClick(MouseEvent event)
	{
		File sel_file = loadFile();
		
		if (sel_file != null)
		{
			if (!sel_file.getName().endsWith(".pdf") && !sel_file.getName().endsWith(".PDF"))
				DialogCreator.showAlertDialog("Attenzione",
						"Tipo file errato",
						"Il file deve essere necessariamente un documento PDF",
						Alert.AlertType.WARNING);
			else
			{
				String codice = jl_codice.getText().replace("Codice:", "").trim();
				utils.NetworkShare ns = NetworkShare.getInstance(""
								+ "\\\\192.168.1.5\\Schede\\",
						"guest",
						"\"\"");
				ns.openConnection();
				if (!ns.isConnectionOpen())
				{
		
					if (isSchedaPresente(true))
					{
						moveSchedaOld(true);
						
						String azione = "Scheda di sicurezza vecchia del prodotto " + codice + " spostata nella cartella old";
						
						inserisciLog(azione);
					}
					
					if (copyFile(sel_file, true))
					{
						DialogCreator.showAlertDialog("",
								"Scheda di sicurezza caricata correttamente",
								"", Alert.AlertType.INFORMATION);
						
						String azione = "Scheda di sicurezza del prodotto " + codice + " caricata";
						
						inserisciLog(azione);
						msdsClick(event);
					}
					else
						DialogCreator.showAlertDialog("Errore",
								"Errore durante il caricamento della scheda di sicurezza",
								"", Alert.AlertType.ERROR);
				}
				if (ns.isConnectionOpen()) {
					ns.closeConnection();
				}
			}
		}
	}
	
	@FXML
	private void showMSDSClick(MouseEvent event)
	{
		openScheda(true);
	}
	
	@FXML
	private void loadSTClick(MouseEvent event)
	{
		File sel_file = loadFile();
		
		if (sel_file != null)
		{
			if (!sel_file.getName().endsWith(".pdf") && !sel_file.getName().endsWith(".PDF"))
				DialogCreator.showAlertDialog("Attenzione",
						"Tipo file errato",
						"Il file deve essere necessariamente un documento PDF",
						Alert.AlertType.WARNING);
			else
			{
				String codice = jl_codice.getText().replace("Codice:", "").trim();
				utils.NetworkShare ns = NetworkShare.getInstance(""
								+ "\\\\192.168.1.5\\Schede\\",
						"guest",
						"\"\"");
				ns.openConnection();
				if (!ns.isConnectionOpen())
				{
					if (isSchedaPresente(false))
					{
						moveSchedaOld(false);
						
						String azione = "Scheda tecnica vecchia del prodotto " + codice + " spostata nella cartella old";
						
						inserisciLog(azione);
					}
					
					if (copyFile(sel_file, false))
					{
						DialogCreator.showAlertDialog("",
								"Scheda tecnica caricata correttamente",
								"", Alert.AlertType.INFORMATION);
						
						String azione = "Scheda tecnica del prodotto " + codice + " caricata";
						
						inserisciLog(azione);
					}
					else
						DialogCreator.showAlertDialog("Errore",
								"Errore durante il caricamento della scheda tecnica",
								"", Alert.AlertType.ERROR);
				}
				if (ns.isConnectionOpen()) {
					ns.closeConnection();
				}
			}
		}
	}
	
	@FXML
	private void showSTClick(MouseEvent event)
	{
		openScheda(false);
	}
	
	@FXML
	private void normativeBtnClick(MouseEvent event)
	{
		OrdineCreaRicercaTRow sel_row = jt_ricerca.getSelectionModel().getSelectedItem();
		
		if (sel_row == null)
			return;
		
		try
		{
			FXMLLoader loader = new FXMLLoader(CucinaColoriGestione.class.getResource("ShowNormativaProdotto.fxml"));
			Parent root = loader.load();
			ShowNormativaProdottoController controller = loader.getController();
			
			controller.initView(sel_row.getCodice(),
					FornitoreSing.getInstance(false).getFornitoreByNome(sel_row.getFornitore()).getCodice());
			
			if (!controller.hasToStayOpen())
			{
				DialogCreator.showAlertDialog("Attenzione",
						"Il prodotto selezionato non è presente in nessuna lista di conformità",
						"", Alert.AlertType.WARNING);
				
				return;
			}
			
			Scene scene = new Scene(root);
			Stage stage_new = new Stage();
			
			stage_new.setScene(scene);
			stage_new.setResizable(false);
			stage_new.centerOnScreen();
			stage_new.show();
		}
		catch (IOException ex)
		{
			ex.printStackTrace();
			netLogger.addLogString("Errore nel metodo normativeBtnClick in InfoProdottiController");
			netLogger.addExceptionLogString(LogType.IO_EXC, ex, "ShowNormativaProdotto.fxml");
		}
	}
	
	@FXML
	private void pericoliBtnClick(MouseEvent event)
	{
		OrdineCreaRicercaTRow sel_row = jt_ricerca.getSelectionModel().getSelectedItem();
		
		if (sel_row == null)
			return;
		
		try
		{
			FXMLLoader loader = new FXMLLoader(CucinaColoriGestione.class.getResource("FR_Show.fxml"));
			Parent root = loader.load();
			FR_ShowController controller = loader.getController();
			
			controller.initView(sel_row.getCodice(),
					FornitoreSing.getInstance(false).getFornitoreByNome(sel_row.getFornitore()).getCodice());
			
			Scene scene = new Scene(root);
			Stage stage_new = new Stage();
			
			stage_new.setScene(scene);
			stage_new.setResizable(false);
			stage_new.centerOnScreen();
			stage_new.showAndWait();
		}
		catch (IOException ex)
		{
			ex.printStackTrace();
			netLogger.addLogString("Errore nel metodo pericoliBtnClick in InfoProdottiController");
			netLogger.addExceptionLogString(LogType.IO_EXC, ex, "ShowNormativaProdotto.fxml");
		}
	}
	
	@FXML
	private void creaEtichettaCampBtnClick(MouseEvent event)
	{
		OrdineCreaRicercaTRow sel_row = jt_ricerca.getSelectionModel().getSelectedItem();
		
		if (sel_row == null)
			return;
		
		String lotto = sceltaLotto(sel_row.getCodice(), sel_row.getFornitore());
		
		if (lotto != null)
		{
			String id = generaSeriale(lotto, sel_row.getCodice(), sel_row.getFornitore());
			TreeMap<String, String> tm_colorante = new TreeMap<>();
			
			tm_colorante.put("codice", sel_row.getCodice());
			tm_colorante.put("nome", sel_row.getNome());
			tm_colorante.put("fornitore", sel_row.getFornitore());
			
			String s_classe = "";
			
			if (!jl_tipologia.getText().isEmpty())
				s_classe = jl_tipologia.getText().split("\\(")[1].replace("(", "").replace(")", "").trim();
			
			tm_colorante.put("classe", s_classe);
			tm_colorante.put("lotto", lotto);
			tm_colorante.put("barcode", id);
			
			CreatePDFEtichettaS cp = new CreatePDFEtichettaS(tm_colorante);
			PrintEtichetta pe = new PrintEtichetta();
			
			pe.setPrinter(MachineConfig.getInstanceData().
					getValoreByParametro("nome stampante etichette"));
			pe.setPath(cp.getPathEtichetta());
			pe.run();
		}
	}
	
	@FXML
	private void creaEtichettaBtnClick(MouseEvent event)
	{
		OrdineCreaRicercaTRow sel_row = jt_ricerca.getSelectionModel().getSelectedItem();
		
		if (sel_row == null)
			return;
		
		String lotto = sceltaLotto(sel_row.getCodice(), sel_row.getFornitore());
		
		if (lotto != null)
		{
			TreeMap<String, String> tm_colorante = new TreeMap<>();
			
			tm_colorante.put("codice", sel_row.getCodice());
			tm_colorante.put("nome", sel_row.getNome());
			tm_colorante.put("fornitore", sel_row.getFornitore());
			
			String s_classe = "";
			
			if (!jl_tipologia.getText().isEmpty())
				s_classe = jl_tipologia.getText().split("\\(")[1].replace("(", "").replace(")", "").trim();
			
			tm_colorante.put("classe", s_classe);
			tm_colorante.put("lotto", lotto);
			
			CreatePDFEtichettaS cp = new CreatePDFEtichettaS(tm_colorante);
			PrintEtichetta pe = new PrintEtichetta();
			
			pe.setPrinter(MachineConfig.getInstanceData().
					getValoreByParametro("nome stampante etichette"));
			pe.setPath(cp.getPathEtichetta());
			pe.run();
		}
	}
	
	@FXML
	private void stampaFoglioCisBtnClick(MouseEvent event)
	{
		OrdineCreaRicercaTRow sel_row = jt_ricerca.getSelectionModel().getSelectedItem();
		
		if (sel_row == null)
			return;
		
		print_etichetta p = new print_etichetta(sel_row.getCodice(),
				FornitoreSing.getInstance(false).getFornitoreByNome(sel_row.getFornitore()).getCodice(),
				"Cisterna");
	}
	
	@FXML
	private void stampaEtichettaManBtnClick(MouseEvent event)
	{
		OrdineCreaRicercaTRow sel_row = jt_ricerca.getSelectionModel().getSelectedItem();
		
		if (sel_row == null)
			return;
		
		print_etichetta p = new print_etichetta(sel_row.getCodice(),
				FornitoreSing.getInstance(false).getFornitoreByNome(sel_row.getFornitore()).getCodice(),
				"Manuale");
	}
	
	private void inserisciLog(String azione)
	{
		ArrayList<TreeMap<String, String>> al_row = new ArrayList<>();
		TreeMap<String, String> tm_row = new TreeMap<>();
		
		tm_row.put("utente", utente.getUsername());
		tm_row.put("azione", azione);
		
		al_row.add(tm_row);
		
		try
		{
			ConnessionePG con = new ConnessionePG(dbTifas);
			
			con.insertAl(al_row, "log_cc");
			con.close();
		}
		catch (SQLException ex)
		{
			ex.printStackTrace();
			netLogger.addLogString("Errore nel metodo inserisciLog in InfoProdottiController");
			netLogger.addExceptionLogString(LogType.SQL_EXC, ex, "");
		}
	}
	
	private boolean copyFile(File f, boolean sicurezza)
	{
		String prodotto = jl_nome.getText().replace("Nome:", "").trim();
		String fornitore = jl_fornitore.getText().replace("Fornitore:", "").trim();
		File f_dest;
		File f_fornitore_folder;
		
		if (sicurezza)
		{
			f_dest = new File(path_sicurezza + fornitore + "\\" + prodotto + ".pdf");
			f_fornitore_folder = new File(path_sicurezza + fornitore);
		}
		else
		{
			f_dest = new File(path_tecnica + fornitore + "\\" + prodotto + ".pdf");
			f_fornitore_folder = new File(path_tecnica + fornitore);
		}
		
		try
		{
			if (!f_fornitore_folder.exists())
				if (!f_fornitore_folder.mkdir())
					return false;
			
			Files.copy(f.toPath(), f_dest.toPath(), StandardCopyOption.REPLACE_EXISTING);
		}
		catch (IOException ex)
		{
			ex.printStackTrace();
			netLogger.addLogString("Errore nel metodo copyFile in InfoProdottiController");
			netLogger.addExceptionLogString(LogType.IO_EXC, ex, "");
			
			return false;
		}
		
		return true;
	}
	
	private void moveSchedaOld(boolean sicurezza)
	{
		File f_scheda;
		File f_old_folder;
		String prodotto = jl_nome.getText().replace("Nome:", "").trim();
		String fornitore = jl_fornitore.getText().replace("Fornitore:", "").trim();
		
		if (sicurezza)
		{
			f_scheda = new File(path_sicurezza + fornitore + "\\" + prodotto + ".pdf");
			f_old_folder = new File(path_sicurezza + fornitore + "\\old\\");
		}
		else
		{
			f_scheda = new File(path_tecnica + fornitore + "\\" + prodotto + ".pdf");
			f_old_folder = new File(path_tecnica + fornitore + "\\old\\");
		}
		
		if (!f_old_folder.exists())
			f_old_folder.mkdir();
		
		try
		{
			BasicFileAttributes bfa = Files.readAttributes(f_scheda.toPath(), BasicFileAttributes.class);
			FileTime creation_time = bfa.lastModifiedTime();
			SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
			String s_creation_time = sdf.format(creation_time.toMillis());
			String s_new_path = f_old_folder.getAbsolutePath() + "\\" + prodotto + "_" + s_creation_time + ".pdf";
			File f_new_scheda = new File(s_new_path);
			
			Files.move(f_scheda.toPath(), f_new_scheda.toPath(), StandardCopyOption.REPLACE_EXISTING);
		}
		catch (IOException ex)
		{
			ex.printStackTrace();
			netLogger.addLogString("Errore nel metodo moveSchedaOld in InfoProdottiController");
			netLogger.addExceptionLogString(LogType.IO_EXC, ex, "");
		}
	}
	
	private boolean isSchedaPresente(boolean sicurezza)
	{
		File f;
		String prodotto = jl_nome.getText().replace("Nome:", "").trim();
		String fornitore = jl_fornitore.getText().replace("Fornitore:", "").trim();
		
		if (sicurezza)
			f = new File(path_sicurezza + fornitore + "\\" + prodotto + ".pdf");
		else
			f = new File(path_tecnica + fornitore + "\\" + prodotto + ".pdf");
		
		return f.exists();
	}
	
	private void openScheda(boolean sicurezza)
	{
		String prodotto = jl_nome.getText().replace("Nome:", "").trim();
		String fornitore = jl_fornitore.getText().replace("Fornitore:", "").trim();
		
		utils.NetworkShare ns = NetworkShare.getInstance(""
						+ "\\\\192.168.1.5\\Schede\\",
				"guest",
				"\"\"");
		ns.openConnection();
		if (!ns.isConnectionOpen())
		{
			String s_path_sic = path_sicurezza + fornitore + "\\" + prodotto + ".pdf";
			String s_path_tec = path_tecnica + fornitore + "\\" + prodotto + ".pdf";
			
			File f_sds = new File(s_path_sic);
			File f_st = new File(s_path_tec);
			
			if (sicurezza)
			{
				if (f_sds.exists())
					new OpenDocument(f_sds);
				else
					DialogCreator.showAlertDialog("Attenzione",
							"La scheda di sicurezza per il prodotto selezionato non è stata trovata",
							"", Alert.AlertType.WARNING);
			}
			else
			{
				if (f_st.exists())
					new OpenDocument(f_st);
				else
					DialogCreator.showAlertDialog("Attenzione",
							"La scheda tecnica per il prodotto selezionato non è stata trovata",
							"", Alert.AlertType.WARNING);
			}
		}
		if (ns.isConnectionOpen()) {
			ns.closeConnection();
		}
	}
	
	public void selColorante()
	{
		OrdineCreaRicercaTRow sel_row = jt_ricerca.getSelectionModel().getSelectedItem();
		
		if (sel_row == null)
			return;
		
		try
		{
			ConnessionePG conPG = new ConnessionePG(dbTifas);
			String s_sql = "SELECT ap.nome, f.nome, ap.tipo, ap.classe, pz.data,"
					+ " pz.prezzo,ap.color_index, ap.note, ap.note_l,"
					+ " ap.qta_ordine_std, ap2f.msds_versione, ap2f.msds_data, ap2f.id_adr_classe, ap2f.id_adr_trasporto, "
					+ " ap2f.id_adr_imballaggio, ap2f.numero_onu, ap.in_produzione, ap.in_quarantena, "
					+ " zdhc.livello_zdhc, zdhc.grs, zdhc.gots "

					+ " FROM archivio_prodotti ap INNER JOIN archivio_prodotti2fornitore ap2f "
					+ " ON ap.codice = ap2f.codice_prodotto "
					+ " INNER JOIN fornitore f ON ap2f.codice_fornitore = f.codice "

					+ " LEFT JOIN archivio_prezzi pz "
					+ " ON ap2f.codice_prodotto = pz.codice AND ap2f.codice_fornitore = pz.codice_fornitore  "

					+ " LEFT JOIN prodotti_zdhc zdhc  "
					+ " ON ap2f.codice_prodotto = zdhc.codice_prodotto AND ap2f.codice_fornitore = zdhc.codice_fornitore  "




					+ " WHERE ap.codice = '" + sel_row.getCodice() + "' "
					+ " AND f.nome = '" + sel_row.getFornitore() + "' "
					+ " ORDER BY pz.data DESC LIMIT 1";
			String s_sql_compl = "SELECT c.metallo, c.qta, c.note"
					+ " FROM archivio_prodotti a, prodotti_comp c"
					+ " WHERE c.id_prodotto = a.codice and c.id_prodotto = '"
					+ sel_row.getCodice() + "'";

			String s_sql_norm =
					"SELECT  pci.normativa, pci.data, pci.versione, pci.esito_text, pci.commenti , pci.sap_codice"
						+ " FROM prodotti2controllo_icea pci  INNER JOIN fornitore f ON pci.codice_fornitore = f.codice  "
							+ " WHERE pci.codice_prodotto = '" +  sel_row.getCodice() + "' AND f.nome = '" + sel_row.getFornitore() + "' AND esito_boolean = true ";


			Vector<Hashtable<String, String>> al_res = conPG.getResult(s_sql);
			Vector<Hashtable<String, String>> al_res_comp = conPG.getResult(s_sql_compl);
			Vector<Hashtable<String, String>> al_res_norm = conPG.getResult(s_sql_norm);

			//MG
			conPG.close();

			ArrayList<MSSQL_TableData> listaNormative = this.singSap.getListaCertificazioni();
			ArrayList<NormativaProdottoTRow> norme = new ArrayList<>();

			for (MSSQL_TableData p : listaNormative)
			{
				NormativaProdottoTRow row = new NormativaProdottoTRow();

				row.setNormativa(p.getName());
				if (al_res_norm.stream().filter( n -> n.get("pci.sap_codice").trim().equalsIgnoreCase(p.getName())).count() > 0){
					row.setCheck(true);
				}else {
					row.setCheck(false);
				}
				norme.add(row);
			}

			//jt_norme.setItems(FXCollections.observableArrayList(norme));


			if (al_res == null || al_res.isEmpty())
			{
				DialogCreator.showAlertDialog("Attenzione",
						"Le informazioni per il prodotto selezionato non sono disponibili",
						"", Alert.AlertType.WARNING);
				
				return;
			}








			
			Hashtable<String, String> tm = al_res.get(0);
			
			if (tm == null)
			{
				DialogCreator.showAlertDialog("Attenzione",
						"Le informazioni per il prodotto selezionato non sono disponibili",
						"", Alert.AlertType.WARNING);
				
				return;
			}



			String livello = tm.get("zdhc.livello_zdhc") == null ? "": "Livello " + tm.get("zdhc.livello_zdhc");
			String gots = tm.get("zdhc.gots") == null ||  tm.get("zdhc.gots").equals("f") ? "": "GOTS";
			String grs = tm.get("zdhc.grs") == null ||  tm.get("zdhc.grs").equals("f") ? "": "GRS";

			String gots_grs = "";

			if (!gots.isEmpty() && !grs.isEmpty()){
				gots_grs = gots + " - " + grs;
			}else {
				gots_grs += gots;
				gots_grs += grs;
			}

			//String gots = tm.get("zdhc.gots") == null ? "": "Livello " + tm.get("zdhc.livello");

			this.jl_zhdc.setText("Zhdc: " + livello + " " + gots_grs);
			
			String s_prezzo = tm.get("pz.prezzo");
			double d_prezzo = 0.0;
			
			try
			{
				d_prezzo = Double.parseDouble(s_prezzo);
			}
			catch (NullPointerException | NumberFormatException ignored)
			{
			}
			
			if (d_prezzo > 0)
				jl_prezzo.setText("Prezzo: " + d_prezzo + " €"
						+ " (" + met.dataENGtoITA(tm.get("pz.data")) + ")");
			else
				jl_prezzo.setText("Prezzo: n.d.");
			
			int i_scorta_minima = 0;
			
			if (tm.get("ap.qta_ordine_std") != null)
				i_scorta_minima = Integer.parseInt(tm.get("ap.qta_ordine_std"));
			
			jl_nome.setText("Nome: " + sel_row.getNome());
			jl_codice.setText("Codice: " + sel_row.getCodice());
			jl_fornitore.setText("Fornitore: " + tm.get("f.nome"));
			jl_qta_ordine.setText("Quantità ordine (Kg): " + i_scorta_minima);
			
			if (tm.get("ap.classe") != null)
				jl_tipologia.setText("Tipo: " + tm.get("ap.tipo") + " (" + tm.get("ap.classe") + ")");
			else
				jl_tipologia.setText("Tipo: " + tm.get("ap.tipo"));
			
			String msds_testo = "";
			
			if (tm.get("ap2f.msds_data") != null)
			{
				msds_testo = tm.get("ap2f.msds_data");
				msds_testo = met.dataENGtoITA(msds_testo);
				
				if (tm.get("ap2f.msds_versione") != null)
					msds_testo += " - Ver. " + tm.get("ap2f.msds_versione");
				
				jl_msds.setText("Scheda di sicurezza: " + msds_testo);
			}
			else
				jl_msds.setText("Scheda di sicurezza: n.d.");
			
			// ctw
			String s_metallo = "";
			
			if (al_res_comp != null && !al_res_comp.isEmpty())
			{
				Hashtable<String, String> tm_comp = al_res_comp.get(0);
				
				if (tm_comp.get("c.metallo") != null)
				{
					double d_perc = 0.0;
					
					try
					{
						if (tm_comp.get("c.qta") != null)
						{
							d_perc = Double.parseDouble(tm_comp.get("c.qta"));
							d_perc = met.approssimaDouble(d_perc, 2);
						}
					}
					catch (NumberFormatException ignored) { }
					
					s_metallo = tm_comp.get("c.metallo") + " " + d_perc + "%";
					
					if (tm_comp.get("c.note") != null && !tm_comp.get("c.note").isEmpty())
						s_metallo += " (" + tm_comp.get("c.note") + ")";
				}
			}
			
			String s_tot = "";
			
			if (!s_metallo.equals(""))
				s_tot = s_metallo + "\n";
			
			if (tm.get("ap.note_1") != null)
				s_tot += tm.get("ap.note_1") + "\n";
			
			if (tm.get("ap.note") != null)
				s_tot += tm.get("ap.note") + "\n";
			
			jta_ctw.setText(s_tot);
			
			paneMSDS.setVisible(true);
			
			if (tm.get("ap.tipo").equals("prodotto") ||  tm.get("ap.classe").equals("ottico"))
				paneST.setVisible(true);
			
			//ADR classe
			if (tm.get("ap2f.id_adr_classe") != null)
			{
				int id_adr_classe = Integer.parseInt(tm.get("ap2f.id_adr_classe"));
				
				for (ADR_Classi adr_c : adr_sing.getClassi())
					if (adr_c.getId() == id_adr_classe)
					{
						jl_adr_classe.setText("ADR classe: " + adr_c.getNumeroClasse() + " - " + adr_c.getDescrizione());
						
						break;
					}
			}
			else
				jl_adr_classe.setText("ADR classe: n.d.");
			
			//ADR traposrto
			if (tm.get("ap2f.id_adr_trasporto") != null)
			{
				int id_adr_trasporto = Integer.parseInt(tm.get("ap2f.id_adr_trasporto"));
				
				for (ADR_Trasporto adr_t : adr_sing.getTrasporti())
					if (adr_t.getId() == id_adr_trasporto)
					{
						jl_adr_trasporto.setText("ADR trasporto: " + adr_t.getNumeroCategoria() + " - " + adr_t.getDescrizione());
						
						break;
					}
			}
			else
				jl_adr_trasporto.setText("ADR trasporto: n.d.");
			
			//ADR imballaggio
			if (tm.get("ap2f.id_adr_imballaggio") != null)
			{
				int id_adr_imballaggio = Integer.parseInt(tm.get("ap2f.id_adr_imballaggio"));
				
				for (ADR_Imballaggio adr_i : adr_sing.getImballaggi())
					if (adr_i.getId() == id_adr_imballaggio)
					{
						jl_adr_imballaggio.setText("ADR gruppo di imballaggio: " + adr_i.getId() + " - " + adr_i.getDescrizione());
						
						break;
					}
			}
			else
				jl_adr_imballaggio.setText("ADR gruppo di imballaggio: n.d.");
			
			//NUMERO ONU
			if (tm.get("ap2f.numero_onu") != null)
				jl_adr_onu.setText("Numero ONU: " + tm.get("ap2f.numero_onu"));
			else
				jl_adr_onu.setText("Numero ONU: n.d.");
			
			//IN PRODUZIONE
			String s = "Stato utilizzo: ";
			
			if (tm.get("ap.in_produzione") != null)
			{
				String in_prod = tm.get("ap.in_produzione");
				
				if (in_prod.equals("t"))
					jl_stato_utilizzo.setText(s + "Produzione");
				else
					jl_stato_utilizzo.setText(s + "Prova");
			}
			else
				jl_stato_utilizzo.setText(s + "n.d.");
			
			//IN QUARANTENA
			String s_q = "Quarantena: ";
			
			if (tm.get("ap.in_quarantena") != null)
			{
				String in_quaran = tm.get("ap.in_quarantena");
				
				if (in_quaran.equals("t"))
					jl_quarantena.setText(s_q + "Si");
				else
					jl_quarantena.setText(s_q + "No");
			}
			else
				jl_quarantena.setText(s_q + "n.d.");
			
			if (utente.getIdGruppo() != 0 && utente.getIdGruppo() != 2)
				jb_storico_aperture.setVisible(true);
			
			if (utente.getIdGruppo() == 3 || utente.getIdGruppo() == 4 || utente.getIdGruppo() == 7)
			{
				jb_edit_prod.setVisible(true);
				jb_disabilita.setVisible(true); //MG : modifica archivio_prodotti2fornitore
				jb_abilita.setVisible(true); //MG : modifica archivio_prodotti2fornitore
			}
			
			if (utente.getIdGruppo() != 0 && utente.getIdGruppo() != 2)
				jb_abilita_disabilita_prod.setVisible(true);

			if (sel_row.getInUso()){
				this.jb_abilita_disabilita_prod.setText("Disabilita");
			}else {
				this.jb_abilita_disabilita_prod.setText("Abilita");
			}


			jb_normative.setDisable(false);
			jb_pericoli.setDisable(false);
			jb_etichetta.setDisable(false);
			jb_etichetta_campione.setDisable(false);
			jb_foglio_cis.setDisable(false);
			jb_etichetta_man.setDisable(false);
			jb_abilita_disabilita_prod.setDisable(false);
			
			setPermessi();
			jb_disabilita.setDisable(!sel_row.isAttivoFornitore()); //MG : modifica archivio_prodotti2fornitore
			jb_abilita.setDisable(sel_row.isAttivoFornitore()); //MG : modifica archivio_prodotti2fornitore
		}
		catch (SQLException ex)
		{
			ex.printStackTrace();
			netLogger.addLogString("Errore nel metodo selColorante in InfoProdottiController");
			netLogger.addExceptionLogString(LogType.SQL_EXC, ex, "");
		}
	}
	
	public void ricercaColorante(String s)
	{
		if (!s.isEmpty())
		{
			ArrayList<OrdineCreaRicercaTRow> al_data = new ArrayList<>();
			ArrayList<Prodotto> v_res = lp.getProdottiRicerca(s, jchek_uso.isSelected());
			
			if (!v_res.isEmpty())
				for (Prodotto p : v_res)
				{
					OrdineCreaRicercaTRow row = new OrdineCreaRicercaTRow();
					
					row.setCodice(p.getCodice());
					row.setNome(p.getNome());
					row.setFornitore(p.getFornitore());

					row.setInUso(p.getUso());

					row.setAttivoFornitore(p.isAttivoFornitore()); //MG : modifica archivio_prodotti2fornitore

					al_data.add(row);
				}
			
			jt_ricerca.setItems(FXCollections.observableArrayList(al_data));
		}
	}
	
	private String sceltaLotto(String codice, String fornitore)
	{
		ArrayList<String> al_lotti = new ArrayList<>();
		
		al_lotti.add("");
		
		try
		{
			ConnessionePG con = new ConnessionePG(dbTifas);
			String sql_magazzino = "SELECT DISTINCT lotto "
					+ " FROM prodotti_magazzino"
					+ " WHERE codice_prodotto = '" + codice + "' "
					+ " AND codice_fornitore = '" + FornitoreSing.getInstance(false).getFornitoreByNome(fornitore).getCodice() + "'";
			String sql_uso = " SELECT lotto "
					+ " FROM prodotti_uso_cc "
					+ " WHERE id_prodotto = '" + codice + "' "
					+ " AND codice_fornitore = '" + FornitoreSing.getInstance(false).getFornitoreByNome(fornitore).getCodice() + "' "
					+ " ORDER BY data_inserimento DESC";
			ArrayList<TreeMap<String, String>> al_res_mag = con.getResultAlTm(sql_magazzino);
			ArrayList<TreeMap<String, String>> al_res_uso = con.getResultAlTm(sql_uso);
			
			con.close();
			
			if (al_res_mag.isEmpty() && al_res_uso.isEmpty())
			{
				DialogCreator.showAlertDialog("Attenzione",
						"Non sono presenti lotti di questo prodotto in magazzino.",
						"", Alert.AlertType.WARNING);
				
				return null;
			}
			else
			{
				if (!al_res_uso.isEmpty())
					al_lotti.add(al_res_uso.get(0).get("lotto"));
						
				if (!al_res_mag.isEmpty())
					for (TreeMap<String, String> tm_res : al_res_mag)
						if (!al_lotti.contains(tm_res.get("lotto")))
							al_lotti.add(tm_res.get("lotto"));
			}
		}
		catch (SQLException e)
		{
			e.printStackTrace();
			netLogger.addLogString("Errore nel metodo sceltaLotto in InfoProdottiController");
			netLogger.addExceptionLogString(LogType.SQL_EXC, e, "");
			
			return null;
		}
		
		if (al_lotti.size() > 2)
		{
			String s = DialogCreator.showChoiceDialog("Lotto",
					"Selezione numero del lotto",
					"Selezionare il numero del lotto",
					al_lotti);
			
			if (s != null && !s.isEmpty())
				return s;
			
			return null;
		}
		else if (al_lotti.size() == 2)
		{
			al_lotti.remove("");
			return al_lotti.get(0);
		}
		else
			return null;
	}
	
	private Integer getMaxIdTifas()
	{
		String select_oid = "SELECT MAX(oid) FROM prodotti_prelievi";
		
		try
		{
			ConnessionePG con = new ConnessionePG(dbTifas);
			Vector<String> v_par = new Vector<>();
			
			v_par.add("id");
			
			Vector<Hashtable<String, String>> v_res_id = con.getResult(select_oid, v_par);
			
			int i_out = Integer.parseInt(v_res_id.get(0).get("id"));
			
			con.close();
			
			return i_out;
		}
		catch (SQLException e)
		{
			e.printStackTrace();
			netLogger.addLogString("Errore nel metodo getMaxIdTifas in InfoProdottiController");
			netLogger.addExceptionLogString(LogType.SQL_EXC, e, select_oid);
			
			return null;
		}
	}
	
	private Integer getMaxIdLab()
	{
		String select_oid = "SELECT MAX(id) FROM campione_prodotto";
		
		try
		{
			ConnessionePG con = new ConnessionePG(dbLab);
			Vector<String> v_par = new Vector<>();
			
			v_par.add("id");
			
			Vector<Hashtable<String, String>> v_res_id = con.getResult(select_oid, v_par);
			
			int i_out = Integer.parseInt(v_res_id.get(0).get("id"));
			
			con.close();
			
			return i_out;
		}
		catch (SQLException e)
		{
			e.printStackTrace();
			netLogger.addLogString("Errore nel metodo getMaxIdLab in InfoProdottiController");
			netLogger.addExceptionLogString(LogType.SQL_EXC, e, select_oid);
			
			return null;
		}
	}
	
	private String generaSeriale(String lotto, String codice, String fornitore)
	{
		Integer id_tifas = getMaxIdTifas();
		Integer id_lab = getMaxIdLab();
		
		if (id_tifas == null || id_lab == null)
			return null;
		
		int i_out;
		
		if (id_tifas > id_lab)
			i_out = id_tifas + 1;
		else
			i_out = id_lab + 1;
			
		try
		{
			ConnessionePG con = new ConnessionePG(dbTifas);
			String insert = "INSERT INTO prodotti_prelievi "
					+ " (id_prodotto, lotto, codice_fornitore, oid) "
					+ " VALUES ('" + codice + "',"
					+ "'" + lotto + "', "
					+ "'" + FornitoreSing.getInstance(false).getFornitoreByNome(fornitore).getCodice() + "', " + i_out + ")";
			
			con.update(insert);
			con.close();
			
			return Integer.toString(i_out);
		}
		catch (SQLException ex)
		{
			ex.printStackTrace();
			netLogger.addLogString("Errore nel metodo generaSeriale in InfoProdottiController");
			netLogger.addExceptionLogString(LogType.SQL_EXC, ex, "");
			
			return null;
		}
	}
	
	@FXML
	private void copiaProdottoBtnClick(MouseEvent event)
	{
		OrdineCreaRicercaTRow sel_row = jt_ricerca.getSelectionModel().getSelectedItem();
		
		if (sel_row == null)
		{
			DialogCreator.showAlertDialog("Attenzione",
					"Selezionare prima un prodotto dalla lista",
					"", Alert.AlertType.WARNING);
			
			return;
		}
		
		tm_prod_copia = lp.copiaProdotto(sel_row.getCodice(), FornitoreSing.getInstance(false).getFornitoreByNome(sel_row.getFornitore()).getCodice(), copyType);
		
		Stage stage = (Stage) jb_copia_prodotto.getScene().getWindow();
		
		stage.close();
	}
	
	public TreeMap<String, String> getProdottoCopia()
	{
		return tm_prod_copia;
	}
	
	@FXML
	private void abilitaDisabilitaBtnClick(MouseEvent me)
	{
		OrdineCreaRicercaTRow sel_row = jt_ricerca.getSelectionModel().getSelectedItem();
		
		if (sel_row == null)
			return;

		try



		{

			String codice = sel_row.getCodice();
			boolean uso = sel_row.getInUso();
			LocalDate dataFineVal = LocalDate.now();
			if (uso == true){
				dataFineVal =  CustomDialogCreator.showDatePicker("Immettere data di fine validaità", "Fine Validità");
				if (dataFineVal == null){

					DialogCreator.showAlertDialog("Attenzione",
							"Impossibile salvare le modifiche al prodotto",
							"", Alert.AlertType.WARNING);
					return;
				}
			}


			my.metodi.ConnessionePG con = new my.metodi.ConnessionePG(dbTifas);

			{

				if (uso == true){
					String sql = "UPDATE archivio_prodotti set uso = " +  ( uso ? "false" : "true" ) +   ", data_fine_utilizzo = '" + dataFineVal.toString() + "' WHERE codice = '"+codice +"'";
					con.update(sql);


					DialogCreator.showAlertDialog("Attenzione",
							"Il prodotto " +  codice + " non è più in uso",
							"", Alert.AlertType.WARNING);


				}else {
					String sql = "UPDATE archivio_prodotti set uso = " +  ( uso ? "false" : "true" ) +   ", data_fine_utilizzo = NULL WHERE codice = '"+codice +"'";
					con.update(sql);


					DialogCreator.showAlertDialog("Attenzione",
							"Il prodotto " +  codice + " è in uso",
							"", Alert.AlertType.INFORMATION);

				}


			}

			{


				String sql = " INSERT INTO archivio_prodotti_uso_log ( codice, uso, data, operatore) ";
				sql +=  " VALUES ('"+codice+"',"+  ( uso ? "false" : "true" ) + ", now(), '"+ 	UserSing.getInstance(false, "").getUtenteLoggato().getUsername() +"'); ";
				con.update(sql);
			}



			con.close();

			ListaProdottiSing.getInstance().reload();
			ricercaColorante(jtf_prodotto.getText().toUpperCase());


		}
		catch (SQLException ex)
		{
			System.err.println(ex.getMessage());
		}



		/*
		try
		{
			FXMLLoader loader = new FXMLLoader(CucinaColoriGestione.class.getResource("StoricoAperture.fxml"));
			Parent root = loader.load();
			StoricoApertureController controller = loader.getController();
			
			controller.initView(sel_row.getCodice(),
					FornitoreSing.getInstance(false).getFornitoreByNome(sel_row.getFornitore()).getCodice());
			
			if (!controller.areAperturePresenti())
			{
				DialogCreator.showAlertDialog("Attenzione",
						"Il prodotto selezionato non è ancora stato aperto",
						"", Alert.AlertType.WARNING);
				
				return;
			}
			
			Scene scene = new Scene(root);
			Stage stage_new = new Stage();
			
			stage_new.setScene(scene);
			stage_new.setResizable(false);
			stage_new.centerOnScreen();
			stage_new.showAndWait();
		}
		catch (IOException ex)
		{
			ex.printStackTrace();
			netLogger.addLogString("Errore nel metodo storicoApertureBtnClick in InfoProdottiController");
			netLogger.addExceptionLogString(LogType.IO_EXC, ex, "StoricoAperture.fxml");
		}


		 */
	}
	
	@FXML
	private void storicoApertureBtnClick(MouseEvent me)
	{
		OrdineCreaRicercaTRow sel_row = jt_ricerca.getSelectionModel().getSelectedItem();
		
		if (sel_row == null)
			return;
		
		try
		{
			FXMLLoader loader = new FXMLLoader(CucinaColoriGestione.class.getResource("StoricoAperture.fxml"));
			Parent root = loader.load();
			StoricoApertureController controller = loader.getController();
			
			controller.initView(sel_row.getCodice(),
					FornitoreSing.getInstance(false).getFornitoreByNome(sel_row.getFornitore()).getCodice());
			
			if (!controller.areAperturePresenti())
			{
				DialogCreator.showAlertDialog("Attenzione",
						"Il prodotto selezionato non è ancora stato aperto",
						"", Alert.AlertType.WARNING);
				
				return;
			}
			
			Scene scene = new Scene(root);
			Stage stage_new = new Stage();
			
			stage_new.setScene(scene);
			stage_new.setResizable(false);
			stage_new.centerOnScreen();
			stage_new.showAndWait();
		}
		catch (IOException ex)
		{
			ex.printStackTrace();
			netLogger.addLogString("Errore nel metodo storicoApertureBtnClick in InfoProdottiController");
			netLogger.addExceptionLogString(LogType.IO_EXC, ex, "StoricoAperture.fxml");
		}
	}
	
	@FXML
	private void editProdBtnClick(MouseEvent me)
	{
		OrdineCreaRicercaTRow sel_row = jt_ricerca.getSelectionModel().getSelectedItem();
		
		if (sel_row == null)
			return;
		
		try
		{
			FXMLLoader loader = new FXMLLoader(CucinaColoriGestione.class.getResource("NuovoProdotto.fxml"));
			Parent root = loader.load();
			NuovoProdottoController controller = loader.getController();
			
			controller.initController(sel_row.getCodice(),
					FornitoreSing.getInstance(false).getFornitoreByNome(sel_row.getFornitore()).getCodice(), true);
			
			Scene scene = new Scene(root);
			Stage stage_new = new Stage();
			
			stage_new.setScene(scene);
			stage_new.setResizable(false);
			stage_new.centerOnScreen();
			stage_new.show();
		}
		catch (IOException ex)
		{
			ex.printStackTrace();
			netLogger.addLogString("Errore nel metodo editProdBtnClick in InfoProdottiController");
			netLogger.addExceptionLogString(LogType.IO_EXC, ex, "NuovoProdotto.fxml");
		}
	}



	Callback<TableColumn<OrdineCreaRicercaTRow, Boolean>, TableCell<OrdineCreaRicercaTRow, Boolean>> booleanCellFactory =
			new Callback<TableColumn<OrdineCreaRicercaTRow, Boolean>, TableCell<OrdineCreaRicercaTRow, Boolean>>() {
				@Override
				public TableCell<OrdineCreaRicercaTRow, Boolean> call(TableColumn<OrdineCreaRicercaTRow, Boolean> p) {
					return new BooleanCell();
				}
			};


	class BooleanCell extends TableCell<OrdineCreaRicercaTRow, Boolean> {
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
			if (!isEmpty()) {
				checkBox.setSelected(item);
			}

	
	//MG : modifica archivio_prodotti2fornitore
	@FXML
	private void disabilitaBtnClick(MouseEvent event)
	{
		cambiaStatoFornitore(false);
	}
	
	//MG : modifica archivio_prodotti2fornitore
	@FXML
	private void abilitaBtnClick(MouseEvent event)
	{
		cambiaStatoFornitore(true);
	}
	
	//MG : modifica archivio_prodotti2fornitore
	private void cambiaStatoFornitore(boolean attivo)
	{
		OrdineCreaRicercaTRow sel_row = jt_ricerca.getSelectionModel().getSelectedItem();
		
		if (sel_row == null || sel_row.isAttivoFornitore() == attivo)
			return;
		
		fornitore.beans.Fornitore fornitoreSel = FornitoreSing.getInstance(false).getFornitoreByNome(sel_row.getFornitore());
		
		if (fornitoreSel == null)
		{
			DialogCreator.showAlertDialog("Attenzione",
					"Il fornitore del prodotto selezionato non è stato trovato",
					"", Alert.AlertType.WARNING);
			
			return;
		}
		
		Boolean conferma = DialogCreator.showConfirmDialogV2("",
				attivo ? "Abilitazione prodotto" : "Disabilitazione prodotto",
				"Vuoi " + (attivo ? "abilitare" : "disabilitare") + " il prodotto " + sel_row.getCodice()
						+ " per il fornitore " + sel_row.getFornitore() + "?",
				"Si", "No");
		
		if (conferma == null || !conferma)
			return;
		
		String flag = attivo ? "t" : "f";
		String sqlAp2f = "UPDATE archivio_prodotti2fornitore "
				+ "SET attivo = '" + flag + "' "
				+ "WHERE codice_prodotto = '" + sel_row.getCodice() + "' "
				+ "AND codice_fornitore = '" + fornitoreSel.getCodice() + "'";
		String sqlUso = "UPDATE archivio_prodotti "
				+ "SET uso = '" + flag + "' "
				+ "WHERE codice = '" + sel_row.getCodice() + "'";
		String sqlAttivi = "SELECT codice_prodotto "
				+ "FROM archivio_prodotti2fornitore "
				+ "WHERE codice_prodotto = '" + sel_row.getCodice() + "' "
				+ "AND (attivo IS NULL OR attivo = 't')";
		
		try
		{
			ConnessionePG con = new ConnessionePG(dbTifas);
			
			con.update(sqlAp2f);
			
			boolean articoloAggiornato = false;
			
			if (attivo)
			{
				con.update(sqlUso);
				articoloAggiornato = true;
			}
			else
			{
				ArrayList<TreeMap<String, String>> alAttivi = con.getResultAlTm(sqlAttivi);
				
				if (alAttivi == null || alAttivi.isEmpty())
				{
					con.update(sqlUso);
					articoloAggiornato = true;
				}
			}
			
			con.close();
			
			String azione = (attivo ? "Abilitato" : "Disabilitato")
					+ " il prodotto " + sel_row.getCodice()
					+ " per il fornitore " + sel_row.getFornitore();
			
			if (articoloAggiornato)
				azione += attivo
						? ". Articolo riabilitato"
						: ". Articolo disabilitato: tutti i fornitori sono disabilitati";
			
			inserisciLog(azione);
			
			String codice = sel_row.getCodice();
			String nomeFornitore = sel_row.getFornitore();
			
			lp.reload();
			ricercaColorante(jtf_prodotto.getText().trim());
			
			OrdineCreaRicercaTRow nuova = null;
			
			for (OrdineCreaRicercaTRow row : jt_ricerca.getItems())
				if (row.getCodice().equals(codice) && row.getFornitore().equals(nomeFornitore))
				{
					nuova = row;
					
					break;
				}
			
			if (nuova != null)
			{
				jt_ricerca.getSelectionModel().select(nuova);
				selColorante();
			}
			else
				clear();
		}
		catch (SQLException ex)
		{
			ex.printStackTrace();
			netLogger.addLogString("Errore nel metodo cambiaStatoFornitore in InfoProdottiController");
			netLogger.addExceptionLogString(LogType.SQL_EXC, ex, sqlAp2f);
		}
	}
}