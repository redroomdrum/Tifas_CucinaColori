package laboratorio;

import adr.ADR_SetDatiController;
import adr.beans.ADR_Classi;
import adr.beans.ADR_Imballaggio;
import adr.beans.ADR_Trasporto;
import cucinacolorigestione.*;
import cucinacolorigestione.beans.Prodotto;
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
import schede.MSDS_SetiDatiController;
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

public class LAB_InfoProdottiController implements Initializable
{
	private final LAB_ListaProdottiSing lp = LAB_ListaProdottiSing.getInstance();
	private final String dbLab = SwitchDB.getIstance().getDbLab();
	public static final String path_sicurezza = "\\\\192.168.2.5\\Schede\\SCHEDE DI SICUREZZA\\";
	//public static final String path_tecnica = "\\\\192.168.2.5\\Schede\\SCHEDE TECNICHE\\";
	//public static final String path_primo_soccorso = "\\\\192.168.2.5\\Schede\\PRIMO SOCCORSO\\";
	private final MachineConfig mc = MachineConfig.getInstanceData();
	private final SingADR adr_sing = SingADR.getInstance(false);
	private final UserData utente = UserSing.getInstance(false, "").getUtenteLoggato();
	private final Metodi met = new Metodi();
	private final NetLogger netLogger = NetLogger.getInstance();
	private Integer copyType = null;
	private TreeMap<String, String> tm_prod_copia = null;
	private final static SingSapMSSQL singSap = SingSapMSSQL.getInstance();
	private final UserSing userSing = UserSing.getInstance(false, "");
	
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
	private Label jl_cass;
	@FXML
	private Pane paneMSDS;
	@FXML
	private Pane paneINFO;
	@FXML
	private ImageView jb_load_msds;



	@FXML
	private TextArea jta_note;
	@FXML
	private Button jb_edit_prod;
	@FXML
	private Button jb_abilita_disabilita_prod;





	@Override
	public void initialize(URL url, ResourceBundle rb) { }
	
	public void initView(String codice, String fornitore, Integer copyType)
	{
		initTableRicerca();
		this.copyType = copyType;
		
		paneMSDS.setVisible(false);
		paneINFO.setVisible(false);
		setPermessi();
		
		if (codice != null && fornitore != null)
			setProdottoSel(codice, fornitore);
		
		jb_edit_prod.setVisible(false);
		jb_abilita_disabilita_prod.setVisible(false);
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
		String uLog = userSing.getUtenteLoggato().getUsername();
		switch (utente.getIdGruppo())
		{
			case 0:
			case 2:
				jb_edit_prod.setVisible(false);
				jb_load_msds.setVisible(false);
				jb_abilita_disabilita_prod.setVisible(false);
				break;
			case 1:
			case 3:
			case 5:
				jb_edit_prod.setVisible(false);
				jb_load_msds.setVisible(false);
				jb_abilita_disabilita_prod.setVisible(false);
				break;
			case 6:
				jb_edit_prod.setVisible(false);
				jb_load_msds.setVisible(false);
				jb_abilita_disabilita_prod.setVisible(false);
				break;
			case 7:
				jb_edit_prod.setVisible(true);
				jb_load_msds.setVisible(true);
				jb_abilita_disabilita_prod.setVisible(true);
				break;
			case 8:
				jb_edit_prod.setVisible(false);
				jb_load_msds.setVisible(false);
				jb_abilita_disabilita_prod.setVisible(false);
				break;
			case 9:
				jb_edit_prod.setVisible(false);
				jb_load_msds.setVisible(false);
				jb_abilita_disabilita_prod.setVisible(false);

				break;
			default:
				break;
		}
		LAB_UtenteSing sing = LAB_UtenteSing.getInstance(false,uLog);
		if(sing.isResponsabile()){
			jb_load_msds.setVisible(true);
			jb_edit_prod.setVisible(true);
			jb_abilita_disabilita_prod.setVisible(true);
		}
	}
	
	private void initTableRicerca()
	{
		jt_ricerca.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);
		jt_ricerca.getItems().clear();

		colCodice.setCellValueFactory(new PropertyValueFactory<>("codice"));
		colNome.setCellValueFactory(new PropertyValueFactory<>("nome"));
		colFornitore.setCellValueFactory(new PropertyValueFactory<>("fornitore"));
		colInUso.setCellValueFactory(new PropertyValueFactory<>("InUso"));
		colInUso.setCellFactory(booleanCellFactory);
		
	}
	
	@FXML
	private void jtfProdottoKeyReleased(KeyEvent event)
	{
		ricercaColorante(jtf_prodotto.getText().trim());
		clear();
	}
	
	public void clear()
	{
		jta_note.setText("");
		jl_tipologia.setText("Tipologia:");
		jl_msds.setText("Scheda di sicurezza:");
		jl_codice.setText("Codice:");
		jl_nome.setText("Nome:");
		jl_fornitore.setText("Fornitore:");
		jl_cass.setText("Cass:");
		paneMSDS.setVisible(false);
		paneINFO.setVisible(false);
		setPermessi();
		
		paneMSDS.setVisible(false);
		setPermessi();
		jb_edit_prod.setVisible(false);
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
					LAB_FornitoreSing.getInstance(false).getFornitoreByNome(sel_row.getFornitore()).getCodice(), true);
			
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
				
				if (isSchedaPresente("SS"))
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
		}
	}
	
	@FXML
	private void showMSDSClick(MouseEvent event)
	{
		openScheda("SS");
	}
	
	@FXML
	private void showPSClick(MouseEvent event)
	{
		openScheda("PS");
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
				
				if (isSchedaPresente("ST"))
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
		}
	}
	
	@FXML
	private void loadPSClick(MouseEvent event)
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
				
				if (isSchedaPresente("PS"))
				{
					moveSchedaOld(false);
					
					String azione = "Scheda primo soccorso vecchia del prodotto " + codice + " spostata nella cartella old";
					
					inserisciLog(azione);
				}
				
				if (copyFile(sel_file, false))
				{
					DialogCreator.showAlertDialog("",
							"Scheda primo soccorso caricata correttamente",
							"", Alert.AlertType.INFORMATION);
					
					String azione = "Scheda primo soccorso del prodotto " + codice + " caricata";
					
					inserisciLog(azione);
				}
				else
					DialogCreator.showAlertDialog("Errore",
							"Errore durante il caricamento della scheda primo soccorso",
							"", Alert.AlertType.ERROR);
			}
		}
	}
	
	@FXML
	private void showSTClick(MouseEvent event)
	{
		openScheda("ST");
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
			ConnessionePG con = new ConnessionePG(dbLab);
			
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
			
		}
		/*else
		{
			f_dest = new File(path_tecnica + fornitore + "\\" + prodotto + ".pdf");
			f_fornitore_folder = new File(path_tecnica + fornitore);
		}*/
		

		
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
		/*else
		{
			f_scheda = new File(path_tecnica + fornitore + "\\" + prodotto + ".pdf");
			f_old_folder = new File(path_tecnica + fornitore + "\\old\\");
		}*/
		

	}
	
	private boolean isSchedaPresente(String tipoSK)
	{
		File f = null;
		String prodotto = jl_nome.getText().replace("Nome:", "").trim();
		String fornitore = jl_fornitore.getText().replace("Fornitore:", "").trim();
		
		if (tipoSK.equalsIgnoreCase("SS"))
			f = new File(path_sicurezza + fornitore + "\\" + prodotto + ".pdf");
		/*else if (tipoSK.equalsIgnoreCase("ST"))
			f = new File(path_tecnica + fornitore + "\\" + prodotto + ".pdf");
		else
			f = new File(path_primo_soccorso + fornitore + "\\" + prodotto + ".pdf");*/
		
		return f.exists();
	}
	
	private void openScheda(String tipoSK)
	{
		String prodotto = jl_nome.getText().replace("Nome:", "").trim();
		String fornitore = jl_fornitore.getText().replace("Fornitore:", "").trim();
		
		
		NetworkShare ns = NetworkShare.getInstance(""
						+ "\\\\192.168.1.5\\Schede\\",
				"guest",
				"");
		if (!ns.isConnectionOpen())
		{
			String s_path_sic = path_sicurezza + fornitore + "\\" + prodotto + ".pdf";
			//String s_path_tec = path_tecnica + fornitore + "\\" + prodotto + ".pdf";
			//String s_path_ps = path_primo_soccorso+ fornitore + "\\" + prodotto + ".pdf";
			
			File f_sds = new File(s_path_sic);
			//File f_st = new File(s_path_tec);
			//File f_ps = new File(s_path_ps);
			
			if (tipoSK.equalsIgnoreCase("SS"))
			{
				if (f_sds.exists())
					new OpenDocument(f_sds);
				else
					DialogCreator.showAlertDialog("Attenzione",
							"La scheda di sicurezza per il prodotto selezionato non è stata trovata",
							"", Alert.AlertType.WARNING);
			}
			/*else if (tipoSK.equalsIgnoreCase("ST"))
			{
				if (f_st.exists())
					new OpenDocument(f_st);
				else
					DialogCreator.showAlertDialog("Attenzione",
							"La scheda tecnica per il prodotto selezionato non è stata trovata",
							"", Alert.AlertType.WARNING);
			}
			else if (tipoSK.equalsIgnoreCase("PS"))
			{
				if (f_st.exists())
					new OpenDocument(f_ps);
				else
					DialogCreator.showAlertDialog("Attenzione",
							"La scheda primo soccorso per il prodotto selezionato non è stata trovata",
							"", Alert.AlertType.WARNING);
			}*/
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
			ConnessionePG conPG = new ConnessionePG(dbLab);
			String s_sql = "SELECT ap.nome, f.nome, ap.tipo, ap.classe, ap.note, ap.stato_fisico, ap2f.msds_versione, ap2f.msds_data "
					+ " FROM archivio_prodotti ap INNER JOIN archivio_prodotti2fornitore ap2f "
					+ " ON ap.codice = ap2f.codice_prodotto "
					+ " INNER JOIN fornitore f ON ap2f.codice_fornitore = f.codice "
					+ " WHERE ap.codice = '" + sel_row.getCodice() + "' "
					+ " AND f.nome = '" + sel_row.getFornitore() + "' "
					// MG  archivio_prodotti2fornitore   
					+ " AND ap2f.attivo = 't' "
					+ " ORDER BY ap.nome DESC LIMIT 1";

			

			Vector<Hashtable<String, String>> al_res = conPG.getResult(s_sql);
			conPG.close();
			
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
			
			jl_nome.setText("Nome: " + sel_row.getNome());
			jl_codice.setText("Codice: " + sel_row.getCodice());
			jl_fornitore.setText("Fornitore: " + tm.get("f.nome"));
		
			
			if (tm.get("ap.classe") != null)
				jl_tipologia.setText("Tipo: " + tm.get("ap.tipo") + " (" + tm.get("ap.classe") + ")");
			else
				jl_tipologia.setText("Tipo: n.d. ");
			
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
			

			
			String s_tot = "";
			if (tm.get("ap.note_1") != null)
				s_tot += tm.get("ap.note_1") + "\n";
			
			if (tm.get("ap.note") != null)
				s_tot += tm.get("ap.note") + "\n";
			
			jta_note.setText(s_tot);
			
			paneMSDS.setVisible(true);
			paneINFO.setVisible(true);

			//Cass
			String cass = "";
			if (tm.get("ap.stato_fisico") != null){
				cass +=  tm.get("ap.stato_fisico");
				jl_cass.setText("Cass: " + cass);
			}
				else
			jl_cass.setText("Cass: n.d.");

			
			if (utente.getIdGruppo() == 3 || utente.getIdGruppo() == 4 || utente.getIdGruppo() == 7)
				jb_edit_prod.setVisible(true);
			
			if (utente.getIdGruppo() != 0 && utente.getIdGruppo() != 2)
				jb_abilita_disabilita_prod.setVisible(true);

			if (sel_row.getInUso()){
				this.jb_abilita_disabilita_prod.setText("Disabilita");
			}else {
				this.jb_abilita_disabilita_prod.setText("Abilita");
			}

			
			jb_abilita_disabilita_prod.setDisable(false);
			
			setPermessi();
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
					al_data.add(row);
				}
			
			jt_ricerca.setItems(FXCollections.observableArrayList(al_data));
		}
	}
	

	
	private Integer getMaxIdTifas()
	{
		String select_oid = "SELECT MAX(oid) FROM prodotti_prelievi";
		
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
			ConnessionePG con = new ConnessionePG(dbLab);
			String insert = "INSERT INTO prodotti_prelievi "
					+ " (id_prodotto, lotto, codice_fornitore, oid) "
					+ " VALUES ('" + codice + "',"
					+ "'" + lotto + "', "
					+ "'" + LAB_FornitoreSing.getInstance(false).getFornitoreByNome(fornitore).getCodice() + "', " + i_out + ")";
			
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

		try	{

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
			ConnessionePG con = new ConnessionePG(dbLab);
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

			LAB_ListaProdottiSing.getInstance().reload();
			ricercaColorante(jtf_prodotto.getText().toUpperCase());


		}
		catch (SQLException ex)
		{
			System.err.println(ex.getMessage());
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
			FXMLLoader loader = new FXMLLoader(CucinaColoriGestione.class.getResource("../cucinacolorigestione/LAB_NuovoProdotto.fxml"));
			Parent root = loader.load();
			LAB_NuovoProdottoController controller = loader.getController();
			
			controller.initController(sel_row.getCodice(),
					LAB_FornitoreSing.getInstance(false).getFornitoreByNome(sel_row.getFornitore()).getCodice(), true);
			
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
			netLogger.addExceptionLogString(LogType.IO_EXC, ex, "LAB_NuovoProdotto.fxml");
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
		}
	}
}