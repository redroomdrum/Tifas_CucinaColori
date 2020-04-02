package cucinacolorigestione;

import adr.ADR_Classi;
import adr.ADR_Imballaggio;
import adr.ADR_SetDatiController;
import adr.ADR_Trasporto;
import frasi_rischio.FR_ShowController;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.BasicFileAttributes;
import java.nio.file.attribute.FileTime;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Hashtable;
import java.util.ResourceBundle;
import java.util.TreeMap;
import java.util.Vector;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.SelectionMode;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;
import javax.swing.JFileChooser;
import javax.swing.filechooser.FileFilter;
import jfx_table_row.OrdineCreaRicercaTRow;
import metodiFX.login.beans.UserData;
import metodiFX.login.singleton.UserSing;
import metodiFX.utils.DialogCreator;
import my.metodi.ConnessionePG;
import my.metodi.MachineConfig;
import my.metodi.Metodi;
import my.metodi.OpenDocument;
import my.metodi.SwitchDB;
import schede.MSDS_SetiDatiController;
import sing.FornitoreSing;
import sing.ListaProdottiSing;
import sing.SingADR;

public class InfoProdottiController implements Initializable
{    
    private DialogCreator dialogCreator = DialogCreator.getInstance();
    private ListaProdottiSing lp = ListaProdottiSing.getIstance();
    private String dbTifas = SwitchDB.getIstance().getDbTifas();
    private String path_sicurezza = "\\\\TIFAS-NAS-1\\Schede\\SCHEDE DI SICUREZZA\\";
    private String path_tecnica = "\\\\TIFAS-NAS-1\\Schede\\SCHEDE TECNICHE\\";
    private MachineConfig mc = MachineConfig.getInstanceData();
    private SingADR adr_sing = SingADR.getInstance(false);
    private UserData utente = UserSing.getInstance(false, "").getUtenteLoggato();
    private Metodi met = new Metodi();
    private TreeMap<String, String> tm_prod_copia = null;
    private Integer copyType = null;
    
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
    
    @Override
    public void initialize(URL url, ResourceBundle rb) { }    
    
    public void initView(String codice, String fornitore, Integer copyType)
    {	
	initTableRicerca();
	this.copyType = copyType;
	jb_copia_prodotto.setVisible(copyType != null);	
	
	if (copyType != null)	
	    if (copyType == 1)
		jb_copia_prodotto.setText("SELEZIONA PRODOTTO");
	
	paneMSDS.setVisible(false);
	paneST.setVisible(false);
	setPermessi();
	
	if (codice != null && fornitore != null)
	    setProdottoSel(codice, fornitore);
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
	if (utente == null || utente.getIdGruppo() == 0 || utente.getIdGruppo() == 2)
	{
	    jb_load_msds.setVisible(false);
	    jb_load_st.setVisible(false);
	    jb_etichetta.setVisible(false);
	    jb_etichetta_campione.setVisible(false);
	    jb_foglio_cis.setVisible(false);
	    jb_etichetta_man.setVisible(false);
	}
	else if (utente.getIdGruppo() == 9)
	{
	    jb_load_msds.setVisible(false);
	    jb_load_st.setVisible(false);
	}
	else if (utente.getIdGruppo() == 1 || utente.getIdGruppo() == 5 ||
		utente.getIdGruppo() == 6 || utente.getIdGruppo() == 7)
	{
	    jb_etichetta.setVisible(false);
	    jb_etichetta_campione.setVisible(false);
	    jb_foglio_cis.setVisible(false);
	    jb_etichetta_man.setVisible(false);
	}
    }
    
    private void initTableRicerca()
    {
	jt_ricerca.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);
	jt_ricerca.getItems().clear();
	
	colCodice.setCellValueFactory(new PropertyValueFactory<>("codice"));
	colNome.setCellValueFactory(new PropertyValueFactory<>("nome"));
	colFornitore.setCellValueFactory(new PropertyValueFactory<>("fornitore"));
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
	
	setPermessi();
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
	if (utente == null || utente.getIdGruppo() == 0 || utente.getIdGruppo() == 2)
	    return;
	
	OrdineCreaRicercaTRow sel_row = jt_ricerca.getSelectionModel().getSelectedItem();
	
	if (sel_row == null)
	    return;
	
	try
	{
	    FXMLLoader loader = new FXMLLoader(CucinaColoriGestione.class.getResource("MSDS_SetiDati.fxml"));	    
	    Parent root = loader.load();
	    MSDS_SetiDatiController controller = loader.getController();
	    
	    controller.initView(sel_row.getCodice(), 
		FornitoreSing.getInstance().getFornitoreByNome(sel_row.getFornitore()).getCodice());
	    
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
	}

	selColorante();
    }

    @FXML
    private void prezzoClick(MouseEvent event)
    {
	if (utente == null || utente.getIdGruppo() == 0 || utente.getIdGruppo() == 2)
	    return;
	
	OrdineCreaRicercaTRow sel_row = jt_ricerca.getSelectionModel().getSelectedItem();
	
	if (sel_row == null)
	    return;
	
	try
	{
	    FXMLLoader loader = new FXMLLoader(CucinaColoriGestione.class.getResource("PrezzoProdotti.fxml"));	    
	    Parent root = loader.load();
	    PrezzoProdottiController controller = loader.getController();
	    
	    controller.initView(sel_row.getCodice(), sel_row.getFornitore());
	    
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
	}

	selColorante();
    }

    @FXML
    private void qtaOrdineClick(MouseEvent event)
    {
	if (utente == null || utente.getIdGruppo() == 0 || utente.getIdGruppo() == 2)
	    return;
	
	OrdineCreaRicercaTRow sel_row = jt_ricerca.getSelectionModel().getSelectedItem();
	
	if (sel_row == null)
	    return;
	
	int i_qta = 0;
	String s_qta = dialogCreator.showInputDialog("", 
		"Inserisci la quantità dell'ordine (Kg.):", "");
	
	if (s_qta != null && s_qta.length() > 0)
	{
	    try
	    {
		i_qta = Integer.parseInt(s_qta);
		
		try
		{
		    ConnessionePG conPG = new ConnessionePG(dbTifas);

		    String sql = "UPDATE archivio_prodotti "
			    + " SET qta_ordine_std = " + i_qta
			    + " WHERE codice = '" + sel_row.getCodice() + "'";

		    conPG.update(sql);
		    conPG.close();

		    selColorante();
		}
		catch (SQLException ex)
		{
		    ex.printStackTrace();
		}
	    }
	    catch (NumberFormatException ex)
	    {
		dialogCreator.showAlertDialog("Attenzione", 
			"Valore della quantità non valido", 
			"Il valore usato per impostare la quantità dell'ordine non è valido.", 
			Alert.AlertType.WARNING);
	    }
	}
    }

    @FXML
    private void setADRClick(MouseEvent event)
    {
	if (utente == null || utente.getIdGruppo() == 0 || utente.getIdGruppo() == 2)
	    return;
	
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
	}
	
	selColorante();
    }

    @FXML
    private void statoUtilizzoClick(MouseEvent event)
    {
	if (utente == null || utente.getIdGruppo() == 0 || utente.getIdGruppo() == 2)
	    return;
	
	OrdineCreaRicercaTRow sel_row = jt_ricerca.getSelectionModel().getSelectedItem();
	
	if (sel_row == null)
	    return;
	
	boolean b_res = dialogCreator.showConfirmDialog("", 
		"Selezione stato di utilizzo", 
		"Seleziona lo stato di utilizzo del prodotto", 
		"Produzione", "Prova");
	
	try
	{
	    ConnessionePG con = new ConnessionePG(dbTifas);
	    String sql_update = "UPDATE archivio_prodotti "
		    + "SET in_produzione = " + b_res + " "
		    + "WHERE codice = '" + sel_row.getCodice() + "'";

	    con.update(sql_update);
	    String azione = "Modifca stato prodotto " + sel_row.getCodice() + " a in produzione = " + b_res;
	    inserisciLog(azione);

	    con.close();
	}
	catch (SQLException ex)
	{
	    ex.printStackTrace();
	}
	
	selColorante();
    }

    @FXML
    private void loadMSDSClick(MouseEvent event)
    {
	JFileChooser jfc = setFileChooser();
	int result = jfc.showOpenDialog(null);
	
	if (result == JFileChooser.APPROVE_OPTION)
	{
	    File sel_file = jfc.getSelectedFile();

	    if (!sel_file.getName().endsWith(".pdf"))	   
		dialogCreator.showAlertDialog("Attenzione", 
			"Tipo file errato", 
			"Il file deve essere necessariamente un documento PDF",
			Alert.AlertType.WARNING);    
	    else
	    {
		String codice = jl_codice.getText().replace("Codice:", "").trim();

		if (isSchedaPresente(true))
		{
		    moveSchedaOld(true);

		    String azione = "Scheda di sicurezza vecchia del prodotto " + codice + " spostata nella cartella old";

		    inserisciLog(azione);
		}

		if (copyFile(sel_file, true))
		{
		    dialogCreator.showAlertDialog("", 
			    "Scheda di sicurezza caricata correttamente", 
			    "", Alert.AlertType.INFORMATION);

		    String azione = "Scheda di sicurezza del prodotto " + codice + " caricata";

		    inserisciLog(azione);
		    msdsClick(event);
		}
		else
		    dialogCreator.showAlertDialog("Errore", 
			    "Errore durante il caricamento della scheda di sicurezza", 
			    "", Alert.AlertType.ERROR);		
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
	JFileChooser jfc = setFileChooser();
	int result = jfc.showOpenDialog(null);

	if (result == JFileChooser.APPROVE_OPTION)
	{
	    File sel_file = jfc.getSelectedFile();

	    if (!sel_file.getName().endsWith(".pdf"))   
		dialogCreator.showAlertDialog("Attenzione", 
			"Tipo file errato", 
			"Il file deve essere necessariamente un documento PDF",
			Alert.AlertType.WARNING);    
	    else
	    {
		String codice = jl_codice.getText().replace("Codice:", "").trim();

		if (isSchedaPresente(false))
		{
		    moveSchedaOld(false);

		    String azione = "Scheda tecnica vecchia del prodotto " + codice + " spostata nella cartella old";

		    inserisciLog(azione);
		}

		if (copyFile(sel_file, false))
		{
		    dialogCreator.showAlertDialog("", 
			    "Scheda tecnica caricata correttamente", 
			    "", Alert.AlertType.INFORMATION);

		    String azione = "Scheda tecnica del prodotto " + codice + " caricata";

		    inserisciLog(azione);
		}
		else
		    dialogCreator.showAlertDialog("Errore", 
			    "Errore durante il caricamento della scheda tecnica", 
			    "", Alert.AlertType.ERROR);	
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
		    FornitoreSing.getInstance().getFornitoreByNome(sel_row.getFornitore()).getCodice());
	    
	    if (!controller.hasToStayOpen())
	    {		
		dialogCreator.showAlertDialog("Attenzione", 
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
		FornitoreSing.getInstance().getFornitoreByNome(sel_row.getFornitore()).getCodice());
	    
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
		s_classe = jl_tipologia.getText().split("(")[1].replace("(", "").replace(")", "").trim();
	    
	    tm_colorante.put("classe", s_classe);
	    tm_colorante.put("lotto", lotto);
	    tm_colorante.put("barcode", id);

	    CreatePDFEtichettaS cp = new CreatePDFEtichettaS(tm_colorante);
	    PrintEtichetta pe = new PrintEtichetta();
	    System.out.println(cp.getPathEtichetta());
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
		s_classe = jl_tipologia.getText().split("(")[1].replace("(", "").replace(")", "").trim();
	    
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
		FornitoreSing.getInstance().getFornitoreByNome(sel_row.getFornitore()).getCodice(), 
		"Cisterna");
    }

    @FXML
    private void stampaEtichettaManBtnClick(MouseEvent event)
    {
	OrdineCreaRicercaTRow sel_row = jt_ricerca.getSelectionModel().getSelectedItem();
	
	if (sel_row == null)
	    return;
	
	print_etichetta p = new print_etichetta(sel_row.getCodice(), 
		FornitoreSing.getInstance().getFornitoreByNome(sel_row.getFornitore()).getCodice(), 
		"Manuale");
    }
    
    private void inserisciLog(String azione)
    {
	String utente = met.getNomePC();
	ArrayList<TreeMap<String, String>> al_row = new ArrayList<>();
	TreeMap<String, String> tm_row = new TreeMap<>();

	tm_row.put("utente", utente);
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
	    System.err.println(ex.getMessage());
	}
    }
    
    private boolean copyFile(File f, boolean sicurezza)
    {
	String prodotto = jl_nome.getText().replace("Nome:", "").trim();
	String fornitore = jl_fornitore.getText().replace("Fornitore:", "").trim();
	File f_dest = null;
	File f_fornitore_folder = null;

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
	    System.err.println(ex.getMessage());
	    return false;
	}

	return true;
    }

    private void moveSchedaOld(boolean sicurezza)
    {
	File f_scheda = null;
	File f_old_folder = null;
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
	    System.err.println(ex.getMessage());
	}
    }

    private boolean isSchedaPresente(boolean sicurezza)
    {
	File f = null;
	String prodotto = jl_nome.getText().replace("Nome:", "").trim();
	String fornitore = jl_fornitore.getText().replace("Fornitore:", "").trim();

	if (sicurezza)
	    f = new File(path_sicurezza + fornitore + "\\" + prodotto + ".pdf");
	else
	    f = new File(path_tecnica + fornitore + "\\" + prodotto + ".pdf");

	return f.exists();
    }

    private JFileChooser setFileChooser()
    {
	JFileChooser jfc = new JFileChooser(System.getProperty("user.home") + "\\Desktop");
	FileFilter pdfFilter = new FileTypeFilter(".pdf", "Documenti PDF");

	jfc.addChoosableFileFilter(pdfFilter);
	jfc.setFileSelectionMode(JFileChooser.FILES_ONLY);
	jfc.setAcceptAllFileFilterUsed(true);

	return jfc;
    }
    
    private void openScheda(boolean sicurezza)
    {
	String prodotto = jl_nome.getText().replace("Nome:", "").trim();
	String fornitore = jl_fornitore.getText().replace("Fornitore:", "").trim();
	String s_path_sic = path_sicurezza + fornitore + "\\" + prodotto + ".pdf";
	String s_path_tec = path_tecnica + fornitore + "\\" + prodotto + ".pdf";

	File f_sds = new File(s_path_sic);
	File f_st = new File(s_path_tec);

	if (sicurezza)
	{
	    if (f_sds.exists())
		new OpenDocument(f_sds);
	    else
		dialogCreator.showAlertDialog("", 
			"Scheda non trovata", 
			"La scheda di sicurezza per il prodotto selezionato non è stata trovata",
			Alert.AlertType.WARNING);
	}
	else
	{
	    if (f_st.exists())
		new OpenDocument(f_st);
	    else
		dialogCreator.showAlertDialog("", 
			"Scheda non trovata", 
			"La scheda tecnica per il prodotto selezionato non è stata trovata",
			Alert.AlertType.WARNING);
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
		    + " ap2f.id_adr_imballaggio, ap2f.numero_onu, ap.in_produzione "
		    + " FROM archivio_prodotti ap INNER JOIN archivio_prodotti2fornitore ap2f "
                    + " ON ap.codice = ap2f.codice_prodotto "
                    + " INNER JOIN fornitore f ON ap2f.codice_fornitore = f.codice "
                    + " LEFT JOIN archivio_prezzi pz "
		    + " ON ap2f.codice_prodotto = pz.codice AND ap2f.codice_fornitore = pz.codice_fornitore  "
                    + " WHERE ap.codice = '" + sel_row.getCodice() + "' "
                    + " AND f.nome = '" + sel_row.getFornitore() + "' "
		    + " ORDER BY pz.data DESC LIMIT 1";

	    String s_sql_compl = "SELECT c.metallo, c.qta, c.note"
		    + " FROM archivio_prodotti a, prodotti_comp c"
		    + " WHERE c.id_prodotto = a.codice and c.id_prodotto = '"
		    + sel_row.getCodice() + "'";
	    Vector v_par_compl = new Vector();
	    v_par_compl.add("metallo");
	    v_par_compl.add("qta");
	    v_par_compl.add("note");

	    Vector v_par = new Vector();
	    v_par.add("nome");
	    v_par.add("fornitore");
	    v_par.add("tipo");
	    v_par.add("classe");
	    v_par.add("prezzo_data");
	    v_par.add("prezzo");
	    v_par.add("ci");
	    v_par.add("ctw_note");
	    v_par.add("ctw_note_l");
	    v_par.add("qta_ordine_std");
	    v_par.add("msds_versione");
	    v_par.add("msds_data");
	    v_par.add("adr_classe");
	    v_par.add("adr_trasporto");
	    v_par.add("adr_imballaggio");
	    v_par.add("numero_onu");
	    v_par.add("in_produzione");

	    Vector v_res = conPG.getResult(s_sql, v_par);
	    Vector v_res_comp = conPG.getResult(s_sql_compl, v_par_compl);

	    conPG.close();

	    System.out.println(v_res.size() + " " + s_sql);
	    System.out.println(v_res_comp.size() + " " + s_sql_compl);

	    try
	    {
		Hashtable ht = (Hashtable) v_res.get(0);

		String s_prezzo = (String) ht.get("prezzo");

		Double d_prezzo = 0.0;
		try
		{
		    d_prezzo = Double.parseDouble(s_prezzo);
		}
		catch (NullPointerException | NumberFormatException e) { }

		if (d_prezzo > 0)		
		    jl_prezzo.setText("Prezzo: " + d_prezzo + " €"
			    + " (" + met.dataENGtoITA((String) ht.get("prezzo_data")) + ")");		
		else		
		    jl_prezzo.setText("Prezzo: n.d.");
		
		int i_scorta_minima = 0;
		
		if (ht.get("qta_ordine_std") != null)		
		    i_scorta_minima = Integer.parseInt((String) ht.get("qta_ordine_std"));		

		jl_nome.setText("Nome: " + sel_row.getNome());
		jl_codice.setText("Codice: " + sel_row.getCodice());
		jl_fornitore.setText("Fornitore: " + ((String) ht.get("fornitore")));
		jl_qta_ordine.setText("Quantità ordine (Kg): " + i_scorta_minima);

		jl_tipologia.setText("Tipo: " + ((String) ht.get("tipo"))
			+ " (" + ((String) ht.get("classe")) + ")");

		String msds_testo = "";

		if (ht.get("msds_data") != null)
		{
		    msds_testo = (String) ht.get("msds_data");
		    msds_testo = met.dataENGtoITA(msds_testo);

		    if (ht.get("msds_versione") != null)		    
			msds_testo += " - Ver. " + ht.get("msds_versione");		    

		    jl_msds.setText("Scheda di sicurezza: " + msds_testo);
		}
		else
		    jl_msds.setText("Scheda di sicurezza: n.d.");
		
		// ctw
		String s_metallo = "";

		try
		{
		    Hashtable ht_comp = (Hashtable) v_res_comp.get(0);
		    
		    if (((String) ht_comp.get("metallo")) != null)
		    {
			double d_perc = 0.0;
			
			try
			{
			    d_perc = Double.parseDouble((String) ht_comp.get("qta"));
			    d_perc = met.approssimaDouble(d_perc, 2);
			    System.out.println("pres metallo");
			}
			catch (NumberFormatException e) { }

			System.out.println("---" + ht_comp.get("metallo"));
			
			if (ht_comp.get("metallo") != null)			
			    s_metallo = ((String) ht_comp.get("metallo") + " "
				    + d_perc + "%");
			
			if (ht_comp.get("note") != null && !((String) ht_comp.get("note")).equals(""))			
			    s_metallo = s_metallo + " (" + (String) ht_comp.get("note") + ")";			
		    }
		}
		catch (ArrayIndexOutOfBoundsException e) { }

		String s_ctw = "";

		if (((String) ht.get("ctw_note")) != null)		
		    s_ctw = ((String) ht.get("ctw_note"));		

		if (((String) ht.get("ctw_note_l")) != null)
		{
		    if (s_ctw.length() == 0)		    
			s_ctw = ((String) ht.get("ctw_note_l"));		    
		    else		    
			s_ctw = s_ctw + "\n"
			    + ((String) ht.get("ctw_note_l"));
		}

		String s_tot = "";

		if (!s_metallo.equals(""))		
		    s_tot = s_metallo + "\n";
		
		if (((String) ht.get("ctw_note_l")) != null)		
		    s_tot = s_tot + ((String) ht.get("ctw_note_l")) + "\n";		

		if (((String) ht.get("ctw_note")) != null)
		    s_tot = s_tot + ((String) ht.get("ctw_note")) + "\n";

		jta_ctw.setText(s_tot);

		paneMSDS.setVisible(true);

		if (!((String) ht.get("tipo")).equals("colorante"))		
		    paneST.setVisible(true);
				
		//ADR classe
		if (((String)ht.get("adr_classe")) != null)
		{
		    int id_adr_classe = Integer.parseInt((String)ht.get("adr_classe"));
		    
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
		if (((String)ht.get("adr_trasporto")) != null)
		{
		    int id_adr_trasporto = Integer.parseInt((String)ht.get("adr_trasporto"));
		    
		    for (ADR_Trasporto adr_t : adr_sing.getTrasporti())
			if (adr_t.getId() == id_adr_trasporto)
			{
			    jl_adr_trasporto.setText("ADR trasporto: " + adr_t.getNumeroCategoria()+ " - " + adr_t.getDescrizione());
			    
			    break;
			}
		}
		else
		    jl_adr_trasporto.setText("ADR trasporto: n.d.");
		
		//ADR imballaggio
		if (((String)ht.get("adr_imballaggio")) != null)
		{
		    int id_adr_imballaggio = Integer.parseInt((String)ht.get("adr_imballaggio"));
		    
		    for (ADR_Imballaggio adr_i : adr_sing.getImballaggi())
			if (adr_i.getId() == id_adr_imballaggio)
			{
			    jl_adr_imballaggio.setText("ADR gruppo di imballaggio: " + adr_i.getId()+ " - " + adr_i.getDescrizione());
			    
			    break;
			}
		}
		else
		    jl_adr_imballaggio.setText("ADR gruppo di imballaggio: n.d.");
		
		//NUMERO ONU
		if (((String)ht.get("numero_onu")) != null)
		    jl_adr_onu.setText("Numero ONU: " + (String)ht.get("numero_onu"));
		else
		    jl_adr_onu.setText("Numero ONU: n.d.");
		
		//IN PRODUZIONE
                String s = "Stato utilizzo: ";
		if (((String)ht.get("in_produzione")) != null)
		{
		    String in_prod = (String)ht.get("in_produzione");
		    
		    if (in_prod.equals("t"))
			jl_stato_utilizzo.setText(s + "Produzione");
		    else
			jl_stato_utilizzo.setText(s + "Prova");
		}
		else
		    jl_stato_utilizzo.setText(s + "n.d.");
	    }
	    catch (java.lang.ArrayIndexOutOfBoundsException e)
	    {
		dialogCreator.showAlertDialog("Attenzione", 
			"Informazioni non disponibili", 
			"Le informazioni per il prodotto selezionato non sono disponibili", 
			Alert.AlertType.WARNING);
	    }
	}
	catch (SQLException ex)
	{
	    ex.printStackTrace();
	}
    }
    
    public void ricercaColorante(String s)
    {
	if (!s.isEmpty())
	{
	    ArrayList<OrdineCreaRicercaTRow> al_data = new ArrayList<>();
	    Vector v_res = lp.getProdottiRicerca(s, jchek_uso.isSelected());

	    if (v_res.size() >= 0)
	    {
		for (int i = 0; i < v_res.size(); i++)
		{
		    Prodotto p = (Prodotto) v_res.get(i);
		    OrdineCreaRicercaTRow row = new OrdineCreaRicercaTRow();

		    row.setCodice(p.getCodice());
		    row.setNome(p.getNome());
		    row.setFornitore(p.getFornitore());
		    
		    al_data.add(row);
		}
	    }
	    
	    ObservableList<OrdineCreaRicercaTRow> data = FXCollections.observableArrayList(al_data);
	    
	    jt_ricerca.setItems(data);
	}
    }
    
    private String sceltaLotto(String codice, String fornitore)
    {
	ArrayList<String> al_lotti = new ArrayList<>();
	al_lotti.add("");
	
	try
	{
	    ConnessionePG con = new ConnessionePG(dbTifas);

	    Vector v_par = new Vector();
	    v_par.add("lotto");

	    String sql_magazzino = "SELECT DISTINCT lotto "
		    + " FROM prodotti_magazzino"
		    + " WHERE codice_prodotto = '" + codice + "' ";
	    Vector v_res_1 = con.getResult(sql_magazzino, v_par);

	    String sql_uso = " SELECT lotto "
		    + " FROM prodotti_uso_cc "
		    + " WHERE id_prodotto = '" + codice + "' "
		    + " ORDER BY data_inserimento DESC";

	    Vector v_res_2 = con.getResult(sql_uso, v_par);

	    con.close();
	    
	    if (v_res_1.size() == 0 && v_res_2.size() == 0)
	    {
		dialogCreator.showAlertDialog("Attenzione", 
			"Non sono presenti lotti di questo prodotto in magazzino.", 
			"", Alert.AlertType.WARNING);
		
		return null;
	    }
	    else
	    {
		for (int i = 0; i < v_res_1.size(); i++)
		{
		    Hashtable ht = (Hashtable) v_res_1.get(i);
		    al_lotti.add((String) ht.get("lotto"));
		}
		
		if (v_res_2.size() > 0)
		{
		    Hashtable ht = (Hashtable) v_res_2.get(0);
		    
		    if (al_lotti.contains((String) ht.get("lotto")) == false)		    
			al_lotti.add((String) ht.get("lotto"));		    
		}
	    }

	}
	catch (SQLException e)
	{
	    e.printStackTrace();
	    
	    return null;
	}

	if (al_lotti.size() > 2)
	{
	    String s = dialogCreator.showChoiceDialog("Lotto", 
		    "Selezione numero del lotto", 
		    "Selezionare il numero del lotto", 
		    al_lotti);

	    if ((s != null) && (s.length() > 0))	    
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
    
    private String generaSeriale(String lotto, String codice, String fornitore)
    {
	try
	{
	    ConnessionePG con = new ConnessionePG(dbTifas);

	    String insert = "INSERT INTO prodotti_prelievi "
		    + " (id_prodotto, lotto, codice_fornitore) "
		    + " VALUES ('" + codice + "',"
		    + "'" + lotto + "', "
		    + "'" + FornitoreSing.getInstance().getFornitoreByNome(fornitore).getCodice() + "')";

	    con.update(insert);

	    String select_oid = "SELECT currval('prodotti_prelievi_oid_seq')";
	    Vector v_par = new Vector();
	    v_par.add("id");
	    Vector v_res_id = con.getResult(select_oid, v_par);

	    Hashtable ht_id = (Hashtable) v_res_id.get(0);
	    String id = (String) ht_id.get("id");
	    con.close();

	    return id;
	}
	catch (SQLException ex)
	{
	    ex.printStackTrace();
	    
	    return null;
	}
    }

    @FXML
    private void copiaProdottoBtnClick(MouseEvent event)
    {
	OrdineCreaRicercaTRow sel_row = jt_ricerca.getSelectionModel().getSelectedItem();
	
	if (sel_row == null)
	{
	    dialogCreator.showAlertDialog("Attenzione", 
		    "Selezionare prima un prodotto dalla lista", 
		    "", Alert.AlertType.WARNING);
	    
	    return;
	}
	
	tm_prod_copia = lp.copiaProdotto(sel_row.getCodice(), FornitoreSing.getInstance().getFornitoreByNome(sel_row.getFornitore()).getCodice(), copyType);
	
	Stage stage = (Stage)jb_copia_prodotto.getScene().getWindow();
	
	stage.close();
    }
    
    public TreeMap<String, String> getProdottoCopia()
    {
	return tm_prod_copia;
    }
}