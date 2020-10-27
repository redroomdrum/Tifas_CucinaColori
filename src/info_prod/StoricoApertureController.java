package info_prod;

import device.utils.CustomLogger;
import info_prod.beans.StoricoApertureDati;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.SelectionMode;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import jfx_table_row.StoricoApertureTRow;
import metodiFX.utils.DateFunction;
import metodiFX.utils.DialogCreator;
import my.metodi.ConnessionePG;
import my.metodi.Metodi;
import my.metodi.SwitchDB;
import sun.reflect.generics.tree.Tree;

import java.net.URL;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

public class StoricoApertureController implements Initializable
{
	private DialogCreator dialogCreator = DialogCreator.getInstance();
	private DateFunction dateFunction = DateFunction.getInstance();
	private String dbTifas = SwitchDB.getIstance().getDbTifas();
	private String codiceProdotto = "";
	private String codiceFornitore = "";
	private ArrayList<StoricoApertureDati> al_dati = new ArrayList<>();
	private Metodi metodi = new Metodi();
	
	@FXML
	private TableView<StoricoApertureTRow> jt_storico;
	@FXML
	private TableColumn<StoricoApertureTRow, String> colLotto;
	@FXML
	private TableColumn<StoricoApertureTRow, String> colPosizione;
	@FXML
	private TableColumn<StoricoApertureTRow, String> colKgAperti;
	@FXML
	private TableColumn<StoricoApertureTRow, String> colDataApertura;
	@FXML
	private TableColumn<StoricoApertureTRow, String> colDataFine;
	
	@Override
	public void initialize(URL location, ResourceBundle resources) { }
	
	public void initView(String codiceProdotto, String codiceFornitore)
	{
		this.codiceProdotto = codiceProdotto;
		this.codiceFornitore = codiceFornitore;
		
		initTable();
		loadDati();
		insertTableDati();
	}
	
	private void initTable()
	{
		jt_storico.getItems().clear();
		jt_storico.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
		
		colLotto.setCellValueFactory(new PropertyValueFactory<>("lotto"));
		colPosizione.setCellValueFactory(new PropertyValueFactory<>("collocazione"));
		colKgAperti.setCellValueFactory(new PropertyValueFactory<>("kgAperti"));
		colDataApertura.setCellValueFactory(new PropertyValueFactory<>("dataApertura"));
		colDataFine.setCellValueFactory(new PropertyValueFactory<>("dataFine"));
	}
	
	private void insertTableDati()
	{
		ArrayList<StoricoApertureTRow> al_data = new ArrayList<>();
		
		for (StoricoApertureDati sad : al_dati)
		{
			StoricoApertureTRow sadtr = new StoricoApertureTRow();
			
			sadtr.setLotto(sad.getLotto());
			sadtr.setCollocazione(sad.getCollocazione());
			sadtr.setKgAperti(Double.toString(metodi.approssimaDouble(sad.getKgAperti(), 2)));
			sadtr.setDataApertura(dateFunction.localDateTime2String(sad.getDataApertura(), "yyyy-MM-dd HH:mm:ss"));
			sadtr.setDataFine(dateFunction.localDateTime2String(sad.getDataFine(), "yyyy-MM-dd HH:mm:ss"));
			
			al_data.add(sadtr);
		}
		
		jt_storico.setItems(FXCollections.observableArrayList(al_data));
	}
	
	private void loadDati()
	{
		try
		{
		    ConnessionePG con = new ConnessionePG(dbTifas);
		    String sql_select = "SELECT lotto, collocazione, peso_lotto, data_inserimento, data_fine " +
				    "FROM prodotti_uso_cc " +
				    "WHERE id_prodotto = '" + codiceProdotto + "' " +
				    "AND codice_fornitore = '" + codiceFornitore + "' " +
				    "ORDER BY data_inserimento";
		    ArrayList<TreeMap<String, String>> al_res = con.getResultAlTm(sql_select);
		    
		    con.close();
		    
		    if (al_res != null && !al_res.isEmpty())
		    {
		    	TreeMap<String, ArrayList<StoricoApertureDati>> tm_temp = new TreeMap<>();
		    	String curr_check = "";
		    	
		    	for (TreeMap<String, String> tm_res : al_res)
			    {
				    String lotto = tm_res.get("lotto");
				    String collocazione = tm_res.get("collocazione");
				    String map_key = lotto + ";" + collocazione;
				    boolean replace = false;
				    StoricoApertureDati storicoApertureDati = new StoricoApertureDati();
				    
				    if (curr_check.equals(map_key))
				    {
					    replace = true;
				    	
					    storicoApertureDati = tm_temp.get(map_key) == null || tm_temp.get(map_key).isEmpty() ?
							    new StoricoApertureDati() :
							    tm_temp.get(map_key).get(tm_temp.get(map_key).size() - 1);
				    }
				    
				    storicoApertureDati.setLotto(lotto);
				    storicoApertureDati.setCollocazione(collocazione);
				    storicoApertureDati.addKgAperti(metodi.approssimaDouble(Double.parseDouble(tm_res.get("peso_lotto")), 2));
				    
				    if (tm_res.get("data_inserimento") != null)
				    {
				    	LocalDateTime ld_ins = dateFunction.string2LocalDateTime(tm_res.get("data_inserimento").split("\\.")[0], "yyyy-MM-dd HH:mm:ss");
				    	
				    	if (storicoApertureDati.getDataApertura() == null || storicoApertureDati.getDataApertura().isAfter(ld_ins))
				    		storicoApertureDati.setDataApertura(ld_ins);
				    }
				    
				    if (tm_res.get("data_fine") != null)
				    {
					    LocalDateTime ld_fine = dateFunction.string2LocalDateTime(tm_res.get("data_fine").split("\\.")[0], "yyyy-MM-dd HH:mm:ss");
					
					    if (storicoApertureDati.getDataFine() == null || storicoApertureDati.getDataFine().isBefore(ld_fine))
						    storicoApertureDati.setDataFine(ld_fine);
				    }
				    else
				    	storicoApertureDati.setDataFine(null);
				    
				    curr_check = map_key;
				    
				    ArrayList<StoricoApertureDati> al_add = tm_temp.getOrDefault(map_key, new ArrayList<>());
				    
				    if (replace)
				    	if (!al_add.isEmpty())
						    al_add.remove(al_add.size() - 1);
				    
				    al_add.add(storicoApertureDati);
				    
				    tm_temp.put(map_key, al_add);
			    }
		    	
		    	al_dati = new ArrayList<>();
		    	
		    	for (Map.Entry<String, ArrayList<StoricoApertureDati>> entry : tm_temp.entrySet())
		    		al_dati.addAll(entry.getValue());
		    }
		    
		    al_dati.sort(Comparator.comparing(StoricoApertureDati::getDataApertura));
		}
		catch (SQLException e)
		{
		    e.printStackTrace();
			CustomLogger.getInstance("CucinaColoriGestione").addSQLExceptionLog(e,"");
		}
	}
	
	public boolean areAperturePresenti()
	{
		return !al_dati.isEmpty();
	}
}