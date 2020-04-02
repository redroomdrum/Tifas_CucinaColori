package cucinacolorigestione;

import fornitore.Fornitore;
import java.net.URL;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Hashtable;
import java.util.ResourceBundle;
import java.util.Vector;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.SelectionMode;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.MouseEvent;
import jfx_table_row.ArriviTRow;
import metodiFX.utils.DateFunction;
import my.metodi.ConnessionePG;
import my.metodi.SwitchDB;
import sing.FornitoreSing;

public class ArriviController implements Initializable
{
    private String dbTifas = SwitchDB.getIstance().getDbTifas();
    private DateFunction dateFunction = DateFunction.getInstance();
    
    @FXML
    private Button jb_cerca;
    @FXML
    private DatePicker jdc_fine;
    @FXML
    private DatePicker jdc_inizio;
    @FXML
    private ComboBox<String> jcb_fornitore;
    @FXML
    private TextField jtf_prodotto;
    @FXML
    private TableView<ArriviTRow> jt_view;
    @FXML
    private TableColumn<ArriviTRow, String> colCodice;
    @FXML
    private TableColumn<ArriviTRow, String> colNome;
    @FXML
    private TableColumn<ArriviTRow, String> colFornitore;
    @FXML
    private TableColumn<ArriviTRow, String> colNumLotti;
    @FXML
    private TableColumn<ArriviTRow, String> colPesoLotto;
    @FXML
    private TableColumn<ArriviTRow, String> colTotQta;
    @FXML
    private TableColumn<ArriviTRow, String> colLotto;
    @FXML
    private TableColumn<ArriviTRow, String> colDataArrivo;
    @FXML
    private TableColumn<ArriviTRow, String> colNumOrdine;
    
    @Override
    public void initialize(URL url, ResourceBundle rb)
    {
	initCBoxFornitore();
	setTableArrivi();
	getListaOrdini();
    }    
    
    private void initCBoxFornitore()
    {
	jcb_fornitore.getItems().clear();
	jcb_fornitore.getItems().add("");
	
	ArrayList<String> al_fornitori = new ArrayList<>();
	
	for (Fornitore fornitore : FornitoreSing.getInstance().getListaFornitori())
	    if (!al_fornitori.contains(fornitore.getNome()))
		al_fornitori.add(fornitore.getNome());
	
	Collections.sort(al_fornitori);
	
	for (String s : al_fornitori)
	    jcb_fornitore.getItems().add(s);
    }
    
    private void setTableArrivi()
    {
	jt_view.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);
	jt_view.getItems().clear();
	
	colCodice.setCellValueFactory(new PropertyValueFactory<>("codice"));
	colNome.setCellValueFactory(new PropertyValueFactory<>("nome"));
	colFornitore.setCellValueFactory(new PropertyValueFactory<>("fornitore"));
	colNumLotti.setCellValueFactory(new PropertyValueFactory<>("numLotti"));
	colPesoLotto.setCellValueFactory(new PropertyValueFactory<>("pesoLotto"));
	colTotQta.setCellValueFactory(new PropertyValueFactory<>("totQta"));
	colLotto.setCellValueFactory(new PropertyValueFactory<>("lotto"));
	colDataArrivo.setCellValueFactory(new PropertyValueFactory<>("dataArrivo"));
	colNumOrdine.setCellValueFactory(new PropertyValueFactory<>("numOrdine"));
    }
    
    private void getListaOrdini()
    {
	try
	{
	    String s_nome = "";
            String s_temp_nome = jtf_prodotto.getText().toUpperCase();
            for (int i = 0; i < s_temp_nome.split(" ").length;i++){
                s_nome = s_nome + s_temp_nome.split(" ")[i]+ "%" ;
            }
            
            Vector v_par = new Vector();
            v_par.add("id");
            v_par.add("nome");   
            v_par.add("fornitore");   
            v_par.add("lotto");    
            v_par.add("num lotti");    
            v_par.add("peso lotto");   
            v_par.add("peso tot");  
            v_par.add("data arrivo");   
            v_par.add("id ordine");  
	    
	    String s_sql = "SELECT ap.codice, ap.nome, f.nome,  "
                    + " pi.lotto, pi.numero_lotti, pi.peso_lotto, "
                    + " pi.numero_lotti * pi.peso_lotto as peso_tot, pi.data_arrivo, pi.id_ordine "
                    + " FROM archivio_prodotti ap, prodotti_in pi, prodotti_ordine po, "
                    + " archivio_prodotti2fornitore ap2f, fornitore f  "
                    + " WHERE ap.codice = ap2f.codice_prodotto "
                    + " AND ap2f.codice_fornitore = f.codice "
                    + " AND ap2f.codice_prodotto = po.id_prodotto AND ap2f.codice_fornitore = po.codice_fornitore "
                    + " AND pi.codice_prodotto = po.id_prodotto AND pi.codice_fornitore = po.codice_fornitore "
                    + " AND po.id = pi.id_ordine";
            
            if (!jtf_prodotto.getText().equals(""))
                s_sql = s_sql  + " AND (ap.nome LIKE '%" + s_nome + "%' OR "
			+ "ap.codice LIKE '%" + s_nome + "%')";
	    
	    if (jcb_fornitore.getSelectionModel().getSelectedItem() != null &&
		    !jcb_fornitore.getSelectionModel().getSelectedItem().isEmpty())
                s_sql = s_sql  + " AND f.nome = '" + 
                        jcb_fornitore.getSelectionModel().getSelectedItem() + "'";
	    
	    if (jdc_inizio.getValue() != null)
		s_sql = s_sql + " AND pi.data_arrivo >= '" +
                       dateFunction.localDate2String(jdc_inizio.getValue(), "yyyy-MM-dd") + " 00:00:00' ";
	    
	    if (jdc_fine.getValue() != null)
		s_sql = s_sql + " AND pi.data_arrivo <= '" +
                       dateFunction.localDate2String(jdc_fine.getValue(), "yyyy-MM-dd") + " 23:59:59' ";
	    
	    s_sql = s_sql  + " ORDER BY pi.data_arrivo DESC, po.data_ordine DESC, f.nome";
            
            System.out.println(s_sql);
           
            ConnessionePG conPG = new ConnessionePG(dbTifas);
            Vector v_res = conPG.getResult(s_sql, v_par);
	    
	    conPG.close();
	    
	    ArrayList<ArriviTRow> al_data = new ArrayList<>();
	    
	    if (v_res != null && !v_res.isEmpty())
		for (int i = 0; i < v_res.size(); i++)
		{
                    Hashtable ht_temp = (Hashtable) v_res.get(i);
		    ArriviTRow row = new ArriviTRow();
		    
		    row.setCodice((String)ht_temp.get("id"));
		    row.setNome((String)ht_temp.get("nome"));
		    row.setFornitore((String)ht_temp.get("fornitore"));
		    row.setNumLotti((String)ht_temp.get("num lotti"));
		    row.setPesoLotto((String)ht_temp.get("peso lotto"));
		    row.setTotQta((String)ht_temp.get("peso tot"));
		    row.setLotto((String)ht_temp.get("lotto"));
		    row.setDataArrivo((String)ht_temp.get("data arrivo"));
		    row.setNumOrdine((String)ht_temp.get("id ordine"));
		    
		    al_data.add(row);
		}
	    
	    ObservableList<ArriviTRow> data = FXCollections.observableArrayList(al_data);
	    
	    jt_view.setItems(data);
	}
	catch (SQLException ex)
	{
	    ex.printStackTrace();
	}
    }

    @FXML
    private void cercaBtnClick(MouseEvent event)
    {
	getListaOrdini();
    }
}
