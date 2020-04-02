package cucinacolorigestione;

import fornitore.Fornitore;
import java.net.URL;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.GregorianCalendar;
import java.util.Hashtable;
import java.util.ResourceBundle;
import java.util.Vector;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.SelectionMode;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.MouseEvent;
import jfx_table_row.MagazzinoTRow;
import my.metodi.ConnessionePG;
import my.metodi.Metodi;
import my.metodi.SwitchDB;
import ordine.AutoCompleteComboBoxListener;
import sing.FornitoreSing;

public class MagazzinoController implements Initializable
{
    private String dbTifas = SwitchDB.getIstance().getDbTifas();
    private Metodi met = new Metodi();
    
    @FXML
    private Button jb_cerca;
    @FXML
    private ComboBox<String> jb_fornitore;
    @FXML
    private TextField jtf_prodotto;
    @FXML
    private TableView<MagazzinoTRow> jt_view_dati;
    @FXML
    private TableColumn<MagazzinoTRow, String> colCodice;
    @FXML
    private TableColumn<MagazzinoTRow, String> colNome;
    @FXML
    private TableColumn<MagazzinoTRow, String> colFornitore;
    @FXML
    private TableColumn<MagazzinoTRow, String> colGiacAttuale;
    @FXML
    private TableColumn<MagazzinoTRow, String> colScortaMin;
    @FXML
    private TableColumn<MagazzinoTRow, String> colConsumoMedio;
    
    @Override
    public void initialize(URL url, ResourceBundle rb)
    {
	new AutoCompleteComboBoxListener<>(jb_fornitore);
	setComboBoxFornitori();
	initTableView();
	getGiacenzaMagazzino();
    }
    
    private void setComboBoxFornitori()
    {
	jb_fornitore.getItems().clear();
	jb_fornitore.getItems().add("");
	
	ArrayList<String> al_fornitori = new ArrayList<>();
	
	for (Fornitore fornitore : FornitoreSing.getInstance().getListaFornitori())
	    if (!al_fornitori.contains(fornitore.getNome()))
		al_fornitori.add(fornitore.getNome());
	
	Collections.sort(al_fornitori);
	
	for (String s : al_fornitori)
	    jb_fornitore.getItems().add(s);
    }
    
    private void initTableView()
    {
	jt_view_dati.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);
	jt_view_dati.getItems().clear();
	
	colCodice.setCellValueFactory(new PropertyValueFactory<>("codice"));
	colNome.setCellValueFactory(new PropertyValueFactory<>("nome"));
	colFornitore.setCellValueFactory(new PropertyValueFactory<>("fornitore"));
	colGiacAttuale.setCellValueFactory(new PropertyValueFactory<>("giacAttuale"));
	colScortaMin.setCellValueFactory(new PropertyValueFactory<>("scortaMin"));
	colConsumoMedio.setCellValueFactory(new PropertyValueFactory<>("consMedioMensile"));
    }

    @FXML
    private void cercaBtnClick(MouseEvent event)
    {
	jt_view_dati.getItems().clear();
	getGiacenzaMagazzino();
    }
    
    private void getGiacenzaMagazzino()
    {
	Vector v_par_g = new Vector();
	v_par_g.add("id");
	v_par_g.add("giacenza");
	
	String s_sql_giacenza = "SELECT codice_prodotto, "
		+ " sum(numero_lotti*peso_lotto) from prodotti_magazzino"
		+ " group by codice_prodotto ";

	Hashtable ht_giacenza = new Hashtable();
	
	try
	{
	    ConnessionePG con_g = new ConnessionePG(dbTifas);
	    Vector v_res_g = con_g.getResult(s_sql_giacenza, v_par_g);
	    
	    con_g.close();
	    
	    for (int i = 0; i < v_res_g.size(); i++)
	    {
		Hashtable ht_temp = (Hashtable) v_res_g.get(i);
		String s_codice = (String) ht_temp.get("id");
		String s_g = (String) ht_temp.get("giacenza");
		
		ht_giacenza.put(s_codice, s_g);
	    }
	    
	    System.out.println(s_sql_giacenza);
	}
	catch (SQLException ex)
	{
	    ex.printStackTrace();
	}
	
	Calendar cal_start_cc = new GregorianCalendar(2013, 8, 1);
	Calendar cal_now = new GregorianCalendar();
	Calendar cal_start = null;

	String s_data_start = "";
	double d_mesi = 10.5;

	long dallaDataMilliSecondi = cal_start_cc.getTimeInMillis();
	long allaDataMilliSecondi = cal_now.getTimeInMillis();
	long millisecondiFraDueDate
		= allaDataMilliSecondi - dallaDataMilliSecondi;
	// conversione in giorni con la divisione intera  
	double giorniFraDueDate_DivInt
		= millisecondiFraDueDate / 86400000;

	if (giorniFraDueDate_DivInt > 365.0)
	{
	    cal_start = cal_now;
	    cal_start.add(Calendar.YEAR, -1);
	    s_data_start = met.getCalToString(cal_start);
	}
	else
	{
	    giorniFraDueDate_DivInt = giorniFraDueDate_DivInt - 15;
	    d_mesi = giorniFraDueDate_DivInt / 30;
	    s_data_start = "2013-09-01";
	}
	
	try
	{
	    ConnessionePG conPG = new ConnessionePG(dbTifas);
	    Vector v_par = new Vector();
	    v_par.add("id");
	    v_par.add("nome");
	    v_par.add("fornitore");
	    v_par.add("scorta minima");
	    v_par.add("consumo");
	    
	    String s_sql = "SELECT ap.codice, ap.nome, f.nome, ap.scorta_min, SUM(cc.peso_lotto)"
		    + " FROM prodotti_uso_cc cc, archivio_prodotti ap, "
		    + " archivio_prodotti2fornitore ap2f, fornitore f "
		    + " WHERE ap.codice = ap2f.codice_prodotto "
		    + " AND ap2f.codice_fornitore = f.codice "
		    + " AND ap2f.codice_prodotto = cc.id_prodotto "
		    + " AND ap2f.codice_fornitore = cc.codice_fornitore "
		    + " AND cc.data_inserimento > '" + s_data_start + "' ";

	    String codice_prodotto_filtro = jtf_prodotto.getText();
	    
	    if (codice_prodotto_filtro != null && !codice_prodotto_filtro.isEmpty())
		codice_prodotto_filtro = codice_prodotto_filtro.trim().replaceAll(" +", " ").trim().toUpperCase();
	    else
		codice_prodotto_filtro = "";
	    
	    ArrayList<String> al_filtro_codice = new ArrayList<>();
	    
	    for (String s : codice_prodotto_filtro.split(" "))
		al_filtro_codice.add(s);

	    String s_filtro_codice = String.join("%", al_filtro_codice);

	    if (!codice_prodotto_filtro.isEmpty())
		s_sql = s_sql + " AND (ap.nome LIKE '%" + s_filtro_codice + "%' OR "
			+ "ap.codice LIKE '%" + s_filtro_codice + "%')";
	    
	    if (jb_fornitore.getSelectionModel().getSelectedItem() != null &&
		    !jb_fornitore.getSelectionModel().getSelectedItem().isEmpty())
		s_sql = s_sql + " AND f.nome = '"
			+ jb_fornitore.getSelectionModel().getSelectedItem() + "' ";

	    s_sql = s_sql + " GROUP BY ap.codice,ap.nome,f.nome, ap.scorta_min"
		    + " ORDER BY f.nome, ap.nome";
	    
	    Vector v_res = conPG.getResult(s_sql, v_par);

	    System.out.println(v_res.size() + " " + s_sql);
	    conPG.close();
	    
	    ArrayList<MagazzinoTRow> al_data = new ArrayList<>();
	    
	    if (v_res.size() >= 0)
		for (int i = 0; i < v_res.size(); i++)
		{
		    Hashtable ht_temp = (Hashtable) v_res.get(i);
		    String s_g = (String) ht_giacenza.get((String) ht_temp.get("id"));
		    int i_cons_periodo = Integer.parseInt((String) ht_temp.get("consumo"));
		    double d_consumo_medio = i_cons_periodo / d_mesi;
		    int i_consumo_medio = 0;
		    int i_scorta_min = 0;
		    
		    if (d_consumo_medio >= 100)
			i_consumo_medio = met.approssimaIntero(d_consumo_medio, 5);
		    else
			i_consumo_medio = met.approssimaIntero(d_consumo_medio, 1);
		    
		    try
		    {
			i_scorta_min = Integer.parseInt((String) ht_temp.get("scorta minima"));
			i_scorta_min = i_scorta_min * 25;
		    }
		    catch (NumberFormatException ex) { }
		    
		    try
		    {
			if (s_g.equals("null") == true)
			    s_g = "0";
		    }
		    catch (NullPointerException e)
		    {
			s_g = "0";
		    }

		    
		    MagazzinoTRow mtr = new MagazzinoTRow();
		    
		    mtr.setCodice((String) ht_temp.get("id"));
		    mtr.setNome((String) ht_temp.get("nome"));
		    mtr.setFornitore((String) ht_temp.get("fornitore"));
		    mtr.setGiacAttuale(s_g);
		    mtr.setScortaMin(Integer.toString(i_scorta_min));
		    mtr.setConsMedioMensile(Integer.toString(i_consumo_medio));
		    
		    al_data.add(mtr);
		}
	    
	    ObservableList<MagazzinoTRow> data = FXCollections.observableArrayList(al_data);
	    
	    jt_view_dati.setItems(data);
	}
	catch (SQLException ex)
	{
	    ex.printStackTrace();
	}
    }
}