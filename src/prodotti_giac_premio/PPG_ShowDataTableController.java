package prodotti_giac_premio;

import java.net.URL;
import java.sql.SQLException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Hashtable;
import java.util.Map;
import java.util.ResourceBundle;
import java.util.TreeMap;
import java.util.Vector;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.SelectionMode;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.control.cell.TextFieldTableCell;
import javafx.scene.input.MouseEvent;
import jfx_table_row.PPG_TableTRow;
import metodiFX.login.beans.UserData;
import metodiFX.login.singleton.UserSing;
import metodiFX.utils.DialogCreator;
import my.metodi.ConnessionePG;
import my.metodi.Metodi;
import my.metodi.SwitchDB;
import sing.FornitoreSing;

public class PPG_ShowDataTableController implements Initializable
{
    private ArrayList<PPG_ProdottoDati> al_dati_prod = new ArrayList<>();
    private SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
    private ArrayList<Integer> al_locked_col = new ArrayList<>();
    private String dbTifas = SwitchDB.getIstance().getDbTifas();
    private DialogCreator dialogCreator = DialogCreator.getInstance();
    private FornitoreSing fornitoreSing = FornitoreSing.getInstance();
    private Metodi met = new Metodi();
    
    @FXML
    private ComboBox<String> jcb_anno;
    @FXML
    private TableView<PPG_TableTRow> jt_view_data;
    @FXML
    private TableColumn<PPG_TableTRow, String> colCodice;
    @FXML
    private TableColumn<PPG_TableTRow, String> colNome;
    @FXML
    private TableColumn<PPG_TableTRow, String> colFornitore;
    @FXML
    private TableColumn<PPG_TableTRow, String> colGennaio;
    @FXML
    private TableColumn<PPG_TableTRow, String> colFebbraio;
    @FXML
    private TableColumn<PPG_TableTRow, String> colMarzo;
    @FXML
    private TableColumn<PPG_TableTRow, String> colAprile;
    @FXML
    private TableColumn<PPG_TableTRow, String> colMaggio;
    @FXML
    private TableColumn<PPG_TableTRow, String> colGiugno;
    @FXML
    private TableColumn<PPG_TableTRow, String> colLuglio;
    @FXML
    private TableColumn<PPG_TableTRow, String> colAgosto;
    @FXML
    private TableColumn<PPG_TableTRow, String> colSettembre;
    @FXML
    private TableColumn<PPG_TableTRow, String> colOttobre;
    @FXML
    private TableColumn<PPG_TableTRow, String> colNovembre;
    @FXML
    private TableColumn<PPG_TableTRow, String> colDicembre;    
    @FXML
    private Button jb_inserisci;
    
    @Override
    public void initialize(URL url, ResourceBundle rb)
    {
	UserData user = UserSing.getInstance(false, "").getUtenteLoggato();
	
	if (user == null || (user.getIdGruppo() != 8 && 
		user.getIdGruppo() != 3 && user.getIdGruppo() != 4))
	    jb_inserisci.setVisible(false);
	
	initTableView();
	setJCBAnno();
	setLockedCol();
	getDatiProdotti();
	getGiacenzeProdotto(getCurrentYear());
	insertDatiTable();
    }
    
    private void initTableView()
    {
	jt_view_data.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);
	jt_view_data.getSelectionModel().setCellSelectionEnabled(true);
	jt_view_data.getItems().clear();
	
	colCodice.setCellValueFactory(new PropertyValueFactory<>("codice"));
	colNome.setCellValueFactory(new PropertyValueFactory<>("nome"));  
	colFornitore.setCellValueFactory(new PropertyValueFactory<>("totale"));
	
	colGennaio.setCellFactory(TextFieldTableCell.forTableColumn());
	colGennaio.setCellValueFactory(new PropertyValueFactory<>("gennaio"));
	colGennaio.setOnEditCommit((TableColumn.CellEditEvent<PPG_TableTRow, String> event) ->
	{
	    ((PPG_TableTRow)event.getTableView().getItems().get(event.getTablePosition().getRow())).setGennaio(event.getNewValue());
	});
	
	colFebbraio.setCellFactory(TextFieldTableCell.forTableColumn());
	colFebbraio.setCellValueFactory(new PropertyValueFactory<>("febbraio"));    
	colFebbraio.setOnEditCommit((TableColumn.CellEditEvent<PPG_TableTRow, String> event) ->
	{
	    ((PPG_TableTRow)event.getTableView().getItems().get(event.getTablePosition().getRow())).setFebbraio(event.getNewValue());
	});
	
	colMarzo.setCellFactory(TextFieldTableCell.forTableColumn());
	colMarzo.setCellValueFactory(new PropertyValueFactory<>("marzo")); 
	colMarzo.setOnEditCommit((TableColumn.CellEditEvent<PPG_TableTRow, String> event) ->
	{
	    ((PPG_TableTRow)event.getTableView().getItems().get(event.getTablePosition().getRow())).setMarzo(event.getNewValue());
	});   
	
	colAprile.setCellFactory(TextFieldTableCell.forTableColumn());
	colAprile.setCellValueFactory(new PropertyValueFactory<>("aprile"));
	colAprile.setOnEditCommit((TableColumn.CellEditEvent<PPG_TableTRow, String> event) ->
	{
	    ((PPG_TableTRow)event.getTableView().getItems().get(event.getTablePosition().getRow())).setAprile(event.getNewValue());
	});    
	
	colMaggio.setCellFactory(TextFieldTableCell.forTableColumn());
	colMaggio.setCellValueFactory(new PropertyValueFactory<>("maggio")); 
	colGennaio.setOnEditCommit((TableColumn.CellEditEvent<PPG_TableTRow, String> event) ->
	{
	    ((PPG_TableTRow)event.getTableView().getItems().get(event.getTablePosition().getRow())).setGennaio(event.getNewValue());
	});
	
	colGiugno.setCellFactory(TextFieldTableCell.forTableColumn());
	colGiugno.setCellValueFactory(new PropertyValueFactory<>("giugno"));   
	colGiugno.setOnEditCommit((TableColumn.CellEditEvent<PPG_TableTRow, String> event) ->
	{
	    ((PPG_TableTRow)event.getTableView().getItems().get(event.getTablePosition().getRow())).setGiugno(event.getNewValue());
	});
	
	colLuglio.setCellFactory(TextFieldTableCell.forTableColumn());
	colLuglio.setCellValueFactory(new PropertyValueFactory<>("luglio")); 
	colLuglio.setOnEditCommit((TableColumn.CellEditEvent<PPG_TableTRow, String> event) ->
	{
	    ((PPG_TableTRow)event.getTableView().getItems().get(event.getTablePosition().getRow())).setLuglio(event.getNewValue());
	});
	
	colAgosto.setCellFactory(TextFieldTableCell.forTableColumn());
	colAgosto.setCellValueFactory(new PropertyValueFactory<>("agosto"));
	colAgosto.setOnEditCommit((TableColumn.CellEditEvent<PPG_TableTRow, String> event) ->
	{
	    ((PPG_TableTRow)event.getTableView().getItems().get(event.getTablePosition().getRow())).setAgosto(event.getNewValue());
	});  
	
	colSettembre.setCellFactory(TextFieldTableCell.forTableColumn());
	colSettembre.setCellValueFactory(new PropertyValueFactory<>("settembre")); 
	colSettembre.setOnEditCommit((TableColumn.CellEditEvent<PPG_TableTRow, String> event) ->
	{
	    ((PPG_TableTRow)event.getTableView().getItems().get(event.getTablePosition().getRow())).setSettembre(event.getNewValue());
	});
	
	colOttobre.setCellFactory(TextFieldTableCell.forTableColumn());
	colOttobre.setCellValueFactory(new PropertyValueFactory<>("ottobre")); 
	colOttobre.setOnEditCommit((TableColumn.CellEditEvent<PPG_TableTRow, String> event) ->
	{
	    ((PPG_TableTRow)event.getTableView().getItems().get(event.getTablePosition().getRow())).setOttobre(event.getNewValue());
	});   
	
	colNovembre.setCellFactory(TextFieldTableCell.forTableColumn());
	colNovembre.setCellValueFactory(new PropertyValueFactory<>("novembre"));
	colNovembre.setOnEditCommit((TableColumn.CellEditEvent<PPG_TableTRow, String> event) ->
	{
	    ((PPG_TableTRow)event.getTableView().getItems().get(event.getTablePosition().getRow())).setNovembre(event.getNewValue());
	});    
	
	colDicembre.setCellFactory(TextFieldTableCell.forTableColumn());
	colDicembre.setCellValueFactory(new PropertyValueFactory<>("dicembre")); 
	colDicembre.setOnEditCommit((TableColumn.CellEditEvent<PPG_TableTRow, String> event) ->
	{
	    ((PPG_TableTRow)event.getTableView().getItems().get(event.getTablePosition().getRow())).setDicembre(event.getNewValue());
	}); 
    }
    
    private void setJCBAnno()
    {
	try
	{
	    int min_anno = getCurrentYear();
	    ConnessionePG con = new ConnessionePG(dbTifas);
	    String sql_select = "SELECT MIN(data_giacenza) "
		    + "FROM prodotti_giacenza";
	    System.out.println(sql_select);
	    Vector v_res = con.getResult(sql_select);
	    
	    con.close();
	    
	    if (!v_res.isEmpty())
	    {
		Hashtable ht = (Hashtable)v_res.get(0);
		
		if (ht.get("MIN(data_giacenza)") != null)
		    min_anno = getAnnoByData((String)ht.get("MIN(data_giacenza)"));
	    }
	    
	    if (min_anno == getCurrentYear())
		jcb_anno.getItems().add(Integer.toString(min_anno));
	    else
		for (int i = min_anno; i <= getCurrentYear(); i++)
		    jcb_anno.getItems().add(Integer.toString(i));
	    
	    jcb_anno.getSelectionModel().select(Integer.toString(getCurrentYear()));
	}
	catch (SQLException ex)
	{
	    ex.printStackTrace();
	}
    }
    
    private void setLockedCol()
    {
	al_locked_col.add(0);
	al_locked_col.add(1);
	al_locked_col.add(2);
	
	int current_month = getCurrentMonth() + 3;
	int max_edit_month = current_month - 1;
	
	for (int i = 3; i < max_edit_month; i++)
	    al_locked_col.add(i);
	
	for (int i = current_month + 1; i < 15; i++)
	    al_locked_col.add(i);
        
	if (!met.getNomePC().equals("CUC-COL-2") || !jb_inserisci.isVisible())
            for (int i = 3; i <= 15; i++)
                al_locked_col.add(i);
    }
    
    private int getMeseByData(String data)
    {
	String[] spl = data.split("-");
	
	return Integer.parseInt(spl[1]);
    }

    private int getAnnoByData(String data)
    {
	String[] spl = data.split("-");
	
	return Integer.parseInt(spl[0]);
    }
    
    private int getCurrentYear()
    {
	return Calendar.getInstance().get(Calendar.YEAR);
    }
    
    private int getCurrentMonth()
    {
	return Calendar.getInstance().get(Calendar.MONTH);
    }
    
    private void getDatiProdotti()
    {
	try
	{
	    ConnessionePG con = new ConnessionePG(dbTifas);
	    String sql_select = "SELECT ap.codice, ap.nome, f.nome "
		    + "FROM archivio_prodotti ap, archivio_prodotti2fornitore ap2f, fornitore f "
		    + "WHERE ap.codice = ap2f.codice_prodotto "
		    + "AND ap2f.codice_fornitore = f.codice "
		    + "AND ap.uso = 't' "
		    + "AND ap.stato_fisico = 'liquido' "
		    + "AND ap.tipo NOT LIKE '%manutenzione%' "
                    + "AND ap.in_produzione = true "
		    + "ORDER BY ap.nome, f.nome";
	    System.out.println(sql_select);
	    Vector v_res = con.getResult(sql_select);
	    
	    con.close();
	    
	    for (Object o : v_res)
	    {
		Hashtable ht = (Hashtable)o;
		String nome = (String)ht.get("ap.nome");
		String codice = (String)ht.get("ap.codice");
		String fornitore = (String)ht.get("f.nome");
		PPG_ProdottoDati ppg_pd = new PPG_ProdottoDati();
		
		ppg_pd.setCodice(codice);
		ppg_pd.setNome(nome);
		ppg_pd.setFornitore(fornitore);
		
		al_dati_prod.add(ppg_pd);
	    }
	}
	catch (SQLException ex)
	{
	    ex.printStackTrace();
	}
    }
    
    private void getGiacenzeProdotto(int anno)
    {
	try
	{
	    ConnessionePG con = new ConnessionePG(dbTifas);
	    String s_in_prod = "";
	    
	    for (int i = 0; i < al_dati_prod.size(); i++)
	    {
		if (i == 0)
		    s_in_prod = "'" + al_dati_prod.get(i).getCodice() + "'";
		else
		    s_in_prod += ",'" + al_dati_prod.get(i).getCodice() + "'";
	    }
	    
	    String sql_select = "SELECT pg.codice_prodotto, pg.data_giacenza, pg.qta, f.nome "
		    + "FROM prodotti_giacenza pg, fornitore f "
		    + "WHERE pg.codice_fornitore = f.codice "
		    + "AND pg.codice_prodotto IN (" + s_in_prod + ") "
		    + "AND pg.data_giacenza >= '" + anno + "-01-01' "
		    + "AND pg.data_giacenza <= '" + anno + "-12-31' "
		    + "ORDER BY pg.data_giacenza";
	    System.out.println(sql_select);
	    Vector v_res = con.getResult(sql_select);
	    	    
	    con.close();

	    if (!v_res.isEmpty())
		for (Object o : v_res)
		{
		    Hashtable ht = (Hashtable)o;
		    String codice = (String)ht.get("pg.codice_prodotto");
		    String fornitore = (String)ht.get("f.nome");
		    String s_data = (String)ht.get("pg.data_giacenza");
		    Date d_data = sdf.parse(s_data);
		    int qta = Integer.parseInt((String)ht.get("pg.qta"));
		    
		    for (PPG_ProdottoDati dato : al_dati_prod)
			if (dato.getCodice().equals(codice) && dato.getFornitore().equals(fornitore))
			    dato.addGiacenza(d_data, qta);
		}
	}
	catch (SQLException ex)
	{
	    ex.printStackTrace();
	}
	catch (ParseException ex)
	{
	    ex.printStackTrace();
	}
    }
    
    private void insertDatiTable()
    {
	jt_view_data.getItems().clear();
	
	ArrayList<PPG_TableTRow> al_data = new ArrayList<>();
	
	for (PPG_ProdottoDati dato : al_dati_prod)
	{
	    PPG_TableTRow row = new PPG_TableTRow();
	    
	    row.setCodice(dato.getCodice());
	    row.setNome(dato.getNome());
	    row.setTotale(dato.getFornitore());
	    
	    TreeMap<Date, Integer> tm_giac = dato.getTmGiacenzaMese();
	    
	    if (!tm_giac.isEmpty())
		for (Map.Entry<Date, Integer> entry : tm_giac.entrySet())
		{
		    int mese = getMeseByData(sdf.format(entry.getKey()));
		    
		    switch (mese)
		    {
			case 1: row.setGennaio(entry.getValue().toString());
			    break;
			case 2: row.setFebbraio(entry.getValue().toString());
			    break;
			case 3: row.setMarzo(entry.getValue().toString());
			    break;
			case 4: row.setAprile(entry.getValue().toString());
			    break;
			case 5: row.setMaggio(entry.getValue().toString());
			    break;
			case 6: row.setGiugno(entry.getValue().toString());
			    break;
			case 7: row.setLuglio(entry.getValue().toString());
			    break;
			case 8: row.setAgosto(entry.getValue().toString());
			    break;
			case 9: row.setSettembre(entry.getValue().toString());
			    break;
			case 10: row.setOttobre(entry.getValue().toString());
			    break;
			case 11: row.setNovembre(entry.getValue().toString());
			    break;
			case 12: row.setDicembre(entry.getValue().toString());
			    break;
			default:
			    break;
		    }
		}
	    
	    al_data.add(row);
	}
	
	ObservableList<PPG_TableTRow> data = FXCollections.observableArrayList(al_data);
	
	jt_view_data.setItems(data);
    }

    @FXML
    private void annoSelectionChange(ActionEvent event)
    {
	String sel_anno = jcb_anno.getSelectionModel().getSelectedItem();
	
	if (sel_anno == null)
	    return;
	
	al_dati_prod = new ArrayList<>();
	
	getDatiProdotti();
	getGiacenzeProdotto(Integer.parseInt(sel_anno));
	insertDatiTable();
    }

    @FXML
    private void inserisciBtnClick(MouseEvent event)
    {
	if (!checkValoriQta())
	{
	    dialogCreator.showAlertDialog("Attenzione",
		    "Inserire solo numeri interi come giacenza", 
		    "", Alert.AlertType.WARNING);
	    
	    return;
	}
	    
	try
	{
	    ConnessionePG con = new ConnessionePG(dbTifas);
	    int selected_year = Integer.parseInt(jcb_anno.getSelectionModel().getSelectedItem());
	    
	    for (PPG_TableTRow row : jt_view_data.getItems())
	    {
		String codice = row.getCodice();
		String codice_fornitore = fornitoreSing.getFornitoreByNome(row.getTotale()).getCodice();
		ArrayList<String> al_valori_mesi = row.getListaValoriMesi();
		
		for (int i = 0; i < al_valori_mesi.size(); i++)
		    if (!al_valori_mesi.get(i).isEmpty())
		    {
			String sql_iu = "INSERT INTO prodotti_giacenza (codice_prodotto, data_giacenza, qta, codice_fornitore) "
				+ "VALUES('" + codice + "', "
				+ "'" + selected_year + "-" + (i + 1) + "-1', "
				+ al_valori_mesi.get(i) + ", "
				+ "'" + codice_fornitore + "') "
				+ "ON CONFLICT (codice_prodotto, data_giacenza, codice_fornitore) "
				+ "DO UPDATE SET qta = " + al_valori_mesi.get(i);
			
			con.update(sql_iu);
		    }
	    }
	    
	    con.close();
	    
	    dialogCreator.showAlertDialog("", 
		    "Inserimento effettuato correttamente", 
		    "", Alert.AlertType.INFORMATION);
	}
	catch (SQLException ex)
	{
	    ex.printStackTrace();
	}
    }
    
    private boolean checkValoriQta()
    {
	for (PPG_TableTRow row : jt_view_data.getItems())
	{
	    ArrayList<String> al_valori_mesi = row.getListaValoriMesi();
	    
	    for (String s : al_valori_mesi)
		if (!s.isEmpty())
		{
		    try
		    {
			Integer.parseInt(s);
		    }
		    catch (NumberFormatException ex)
		    {
			return false;
		    }
		}
	}
	
	return true;
    }

    @FXML
    private void colMeseEditStart(TableColumn.CellEditEvent<PPG_TableTRow, String> event)
    {
	if (al_locked_col.contains(event.getTablePosition().getColumn()))
	    jt_view_data.edit(-1, null);
    }
}