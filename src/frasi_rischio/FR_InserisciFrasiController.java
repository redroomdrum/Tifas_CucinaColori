package frasi_rischio;

import fornitore.FornitoreProdotto;
import java.net.URL;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Map;
import java.util.ResourceBundle;
import java.util.TreeMap;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.SelectionMode;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TablePosition;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.CheckBoxTableCell;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;
import jfx_table_row.FrasiRischioInsertTRow;
import metodiFX.utils.DialogCreator;
import my.metodi.ConnessionePG;
import my.metodi.Metodi;
import my.metodi.SwitchDB;
import sing.FR_Sing;
import sing.FornitoreSing;

public class FR_InserisciFrasiController implements Initializable
{
    private String dbTifas = SwitchDB.getIstance().getDbTifas();
    private FR_Sing fr_sing = FR_Sing.getInstance();
    private String codice_prodotto = "";
    private String codice_fornitore = "";
    private Metodi met = new Metodi();
    private TreeMap<String, ArrayList<FrasiRischioInsertTRow>> tm_frasi_sel = new TreeMap<>();
    private DialogCreator dialogCreator = DialogCreator.getInstance();
    
    @FXML
    private Label jl_prodotto;
    @FXML
    private ListView<String> jl_tipo_frasi;
    @FXML
    private Button jb_salva;
    @FXML
    private TableView<FrasiRischioInsertTRow> jt_view;
    @FXML
    private TableColumn<FrasiRischioInsertTRow, String> colCodice;
    @FXML
    private TableColumn<FrasiRischioInsertTRow, String> colNota;
    @FXML
    private TableColumn<FrasiRischioInsertTRow, Boolean> colSel;
    @FXML
    private TextField jtf_cerca_frase;
    
    @Override
    public void initialize(URL url, ResourceBundle rb) { }    
    
    public void initView(String codice_prodotto, String codice_fornitore)
    {
	this.codice_prodotto = codice_prodotto;
	this.codice_fornitore = codice_fornitore;
	
	FornitoreProdotto p = FornitoreSing.getInstance().getProdottoByCodici(codice_prodotto, codice_fornitore);
	
	jl_prodotto.setText("Prodotto: " + p.getCodiceProdotto()+ " - " + p.getNomeProdotto());
	
	initList();
	initTable();
	
	for (String s : jl_tipo_frasi.getItems())
	{
	    jl_tipo_frasi.getSelectionModel().select(s);
	    fraseClick(null);
	}
	
	jl_tipo_frasi.getSelectionModel().select(0);
	fraseClick(null);
    }
    
    private void initList()
    {
	jl_tipo_frasi.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);
	jl_tipo_frasi.getItems().clear();
	
	for (String s : fr_sing.getListaFrasi().keySet())
	    jl_tipo_frasi.getItems().add(s);
    }
    
    private void initTable()
    {
	jt_view.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);
	jt_view.getSelectionModel().setCellSelectionEnabled(true);
	jt_view.getItems().clear();
	
	colCodice.setCellValueFactory(new PropertyValueFactory<>("codice"));
	colNota.setCellValueFactory(new PropertyValueFactory<>("nota"));
	colSel.setCellFactory(column -> new CheckBoxTableCell<>());
	colSel.setCellValueFactory(cellData ->
	{
	    FrasiRischioInsertTRow cellValue = cellData.getValue();
	    SimpleBooleanProperty property = cellValue.getSel();

	    property.addListener((observable, oldValue, newValue) -> cellValue.setSel(new SimpleBooleanProperty(newValue)));

	    return property;
	});
    }

    @FXML
    private void fraseClick(MouseEvent event)
    {
	String sel_frase = jl_tipo_frasi.getSelectionModel().getSelectedItem();
	
	if (sel_frase == null)
	    return;
	
	initTable();
	
	ArrayList<FrasiRischioInsertTRow> al_data = tm_frasi_sel.get(sel_frase);
	
	if (al_data == null)
	{
	    al_data = new ArrayList<>();
	    
	    for (FR_Frasi frase : fr_sing.getListaFrasiByTipo(sel_frase))
	    {
		FrasiRischioInsertTRow row = new FrasiRischioInsertTRow();
		
		row.setCodice(frase.getCodice());
		row.setNota(String.join("\n", met.splitLineText(frase.getNota(), 82)));
		row.setSel(new SimpleBooleanProperty(isFraseSelForProd(frase)));
		
		al_data.add(row);
	    }
	    
	    tm_frasi_sel.put(sel_frase, al_data);
	}
	
	ObservableList<FrasiRischioInsertTRow> data = FXCollections.observableArrayList(al_data);
	
	jt_view.setItems(data);
    }
    
    private boolean isFraseSelForProd(FR_Frasi frase)
    {
	for (FR_Frasi frase_prod : fr_sing.getListaFrasiByCodici(codice_prodotto, codice_fornitore))
	    if (frase_prod.getCodice().equals(frase.getCodice()))
		return true;
	
	return false;
    }

    @FXML
    private void salvaBtnClick(MouseEvent event)
    {
	ArrayList<TreeMap<String, String>> al_row_insert = new ArrayList<>();
	
	for (Map.Entry<String, ArrayList<FrasiRischioInsertTRow>> entry : tm_frasi_sel.entrySet())
	    for (FrasiRischioInsertTRow row : entry.getValue())
		if (row.getSel().get())
		{
		    TreeMap<String, String> tm_row = new TreeMap<>();
		    
		    tm_row.put("codice_prodotto", codice_prodotto);
		    tm_row.put("codice_fornitore", codice_fornitore);
		    tm_row.put("valore", row.getCodice());
		    
		    al_row_insert.add(tm_row);
		}
	
	try
	{
	    ConnessionePG con = new ConnessionePG(dbTifas);
	    String sql_delete = "DELETE FROM prodotti2frasi "
		    + "WHERE codice_prodotto = '" + codice_prodotto + "' "
		    + "AND codice_fornitore = '" + codice_fornitore + "'";
	    
	    con.update(sql_delete);
	    con.insertAl(al_row_insert, "prodotti2frasi");
	    
	    con.close();
	    
	    Stage stage = (Stage)jb_salva.getScene().getWindow();
	    
	    stage.close();
	}
	catch (SQLException ex)
	{
	    ex.printStackTrace();
	    dialogCreator.showAlertDialog("Errore", 
		    "Si è verificato un errore durante l'aggiornamento delle frasi di rischio", 
		    "", Alert.AlertType.ERROR);
	}
    }

    @FXML
    private void cercaFraseKeyReleased(KeyEvent event)
    {
	String sel_frase = jl_tipo_frasi.getSelectionModel().getSelectedItem();
	
	if (sel_frase == null)
	    return;
	
	String testo = jtf_cerca_frase.getText().trim();
	
	if (testo.isEmpty())
	    fraseClick(null);
	else
	{
	    ArrayList<FrasiRischioInsertTRow> al_data = tm_frasi_sel.get(sel_frase);
	    ArrayList<FrasiRischioInsertTRow> al_data_show = new ArrayList<>();
	    ArrayList<FR_Frasi> al_frasi_filtro = fr_sing.filtraFrasi(fr_sing.getListaFrasiByTipo(sel_frase), testo);
	    
	    if (!al_frasi_filtro.isEmpty())
		for (FR_Frasi frase : al_frasi_filtro)
		    for (FrasiRischioInsertTRow row : al_data)
			if (row.getCodice().equals(frase.getCodice()))
			{
			    al_data_show.add(row);
			    
			    break;
			}
	    
	    ObservableList<FrasiRischioInsertTRow> data = FXCollections.observableArrayList(al_data_show);
	
	    jt_view.setItems(data);
	}
    }

    @FXML
    private void jtViewClick(MouseEvent event)
    {
	ObservableList<TablePosition> al_cells_sel = jt_view.getSelectionModel().getSelectedCells();
	
	if (al_cells_sel == null || al_cells_sel.isEmpty())
	    return;
	
	TablePosition sel_cell = al_cells_sel.get(0);
	
	if (sel_cell.getColumn() != 2)
	    return;
	
	FrasiRischioInsertTRow row_sel = jt_view.getItems().get(sel_cell.getRow());
	
	if (row_sel == null)
	    return;
	
	String sel_frase = jl_tipo_frasi.getSelectionModel().getSelectedItem();
	ArrayList<FrasiRischioInsertTRow> al_row = tm_frasi_sel.get(sel_frase);
	
	for (FrasiRischioInsertTRow row : al_row)
	    if (row.getCodice().equals(row_sel.getCodice()))
	    {
		row.setSel(row_sel.getSel());
		
		break;
	    }
	
	tm_frasi_sel.replace(sel_frase, al_row);
    }
}