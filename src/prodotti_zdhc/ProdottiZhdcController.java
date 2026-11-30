package prodotti_zdhc;

import cucinacolorigestione.CucinaColoriGestione;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.value.ObservableValueBase;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.CheckBoxTableCell;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;
import jfx_table_row.ProdottiZdhcTRow;
import jfx_table_row.StoricoOrdiniTRow;
import metodiFX.jfx.beans.ImageColumnProperty;
import metodiFX.login.singleton.UserSing;
import metodiFX.utils.DialogCreator;
import my.metodi.ConnessionePG;
import my.metodi.Metodi;
import my.metodi.SwitchDB;
import network.NetLogger;
import network.beans.LogType;
import ordini.OrdineCreaController;

import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
import java.util.*;

public class ProdottiZhdcController implements Initializable
{
	private static final String dbTifas = SwitchDB.getIstance().getDbTifas();
	private final Metodi metodi = new Metodi();
	private static final NetLogger netLogger = NetLogger.getInstance();
	

	@FXML
	private TableView<ProdottiZdhcTRow> jt_view;
	
	@FXML
	private TableColumn<ProdottiZdhcTRow, Boolean> colCheckBox;
	@FXML
	private TableColumn<ProdottiZdhcTRow, String> colCodice;
	@FXML
	private TableColumn<ProdottiZdhcTRow, String> colNome;
	@FXML
	private TableColumn<ProdottiZdhcTRow, String> colFornitore;
	@FXML
	private TableColumn<ProdottiZdhcTRow, String> colZdhc;
	@FXML
	private TableColumn<ProdottiZdhcTRow, String> colVincolo;
	@FXML
	private TableColumn<ProdottiZdhcTRow, ImageView> colZdhcEdit;

	@FXML
	private TableColumn<ProdottiZdhcTRow, Boolean> colGots;

	@FXML
	private TableColumn<ProdottiZdhcTRow, Boolean> colGrs;
	
	@FXML
	private TextField jtf_prodotto;
	@FXML
	private Button jb_aggiorna;

	
	String s_data_start = "2012-12-31";
	
	@Override
	public void initialize(URL url, ResourceBundle rb)
	{
		initTableProdotti();
		fillTable(getListaProdottiZDHC(s_data_start,null));
		//getListaOrdini();



	}
	

	
	private void initTableProdotti()
	{
		jt_view.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);
		jt_view.getItems().clear();
		
		colCodice.setCellValueFactory(new PropertyValueFactory<>("codice"));
		colNome.setCellValueFactory(new PropertyValueFactory<>("nome"));
		colFornitore.setCellValueFactory(new PropertyValueFactory<>("fornitore"));
		colZdhc.setCellValueFactory(new PropertyValueFactory<>("zdhc"));
		colVincolo.setCellValueFactory(new PropertyValueFactory<>("vincolo"));

		colGots.setCellFactory(column -> new CheckBoxTableCell<>());
		colGots.setCellValueFactory(cellData ->
		{
			ProdottiZdhcTRow cellValue = cellData.getValue();
			SimpleBooleanProperty property = cellValue.GOTS;
			return property;
		});

		colGrs.setCellFactory(column -> new CheckBoxTableCell<>());
		colGrs.setCellValueFactory(cellData ->
		{
			ProdottiZdhcTRow cellValue = cellData.getValue();
			SimpleBooleanProperty property = cellValue.GRS;
			return property;
		});


		colCheckBox.setCellFactory(column -> new CheckBoxTableCell<>());
		colCheckBox.setCellValueFactory(cellData ->
		{
			ProdottiZdhcTRow cellValue = cellData.getValue();
			SimpleBooleanProperty property = cellValue.getUsoProperty();
			
			property.addListener((observable, oldValue, newValue) -> cellValue.setInUso(new SimpleBooleanProperty(newValue)));
			
			return property;
		});
		colZdhcEdit.setCellValueFactory((TableColumn.CellDataFeatures<ProdottiZdhcTRow, ImageView> param) ->
				new ObservableValueBase<ImageView>()
				{
					@Override
					public ImageView getValue()
					{
						return param.getValue().getEdit() != null ? param.getValue().getEdit().get() : null;
					}
				}
		);
	}
	
	@FXML
	private void jtfProdottoKeyReleased(KeyEvent event)
	{
		ricercaColorante(jtf_prodotto.getText().trim());
	}
	
	@FXML
	private void jt_viewClick(MouseEvent mouseEvent)
	{
		if (jt_view.getSelectionModel().getSelectedCells().isEmpty())
			return;
		
		TablePosition sel_pos = jt_view.getSelectionModel().getSelectedCells().get(0);
		
		if (sel_pos == null)
			return;
		
		if (sel_pos.getColumn() != 8)
			return;
		
		ProdottiZdhcTRow sel_row = jt_view.getSelectionModel().getSelectedItem();
		
		if (sel_row == null)
			return;
		
		try
		{
			FXMLLoader loader = new FXMLLoader(CucinaColoriGestione.class.getResource("ZDHC_InserisciModifica.fxml"));
			Parent root = loader.load();
			InsModZhdcController controller = loader.getController();
			
			controller.initView(sel_row);
			
			Scene scene = new Scene(root);
			Stage stage_new = new Stage();
			
			stage_new.setScene(scene);
			stage_new.setResizable(false);
			stage_new.centerOnScreen();
			stage_new.showAndWait();
			
			//frSing = FR_Sing.getInstance(true);
			//jtViewFrasiClick(null);

			this.aggiornaBtnClick(null);
		}
		catch (IOException ex)
		{
			ex.printStackTrace();
			NetLogger.getInstance().addLogString("Errore nel metodo jtViewProdClick in FR_GestioneController");
			NetLogger.getInstance().addExceptionLogString(LogType.IO_EXC, ex, "FR_InserisciFrasi.fxml");
		}
	}
	
	public void ricercaColorante(String s)
	{
		if (!s.isEmpty())
		{
			fillTable(getListaProdottiZDHC(s_data_start,s));
		}
	}
	
	private void fillTable(ArrayList<TreeMap<String, String>> al_res)
	{
		ArrayList<ProdottiZdhcTRow> al_row = new ArrayList<>();

		for (TreeMap<String, String> prod : al_res) {
			ProdottiZdhcTRow row = new ProdottiZdhcTRow();
			row.setCodice(prod.get("ap.codice"));
			row.setNome(prod.get("ap.nome"));
			row.setFornitore(prod.get("f.nome"));
			row.setZdhc(prod.get("pz.livello_zdhc"));
			row.setVincolo(prod.get("pz.vincolo"));
			row.setCodiceFornitore(prod.get("f.codice"));
			row.setGOTS(prod.get("pz.gots") ==null ? false : prod.get("pz.gots").equals("t"));
			row.setGRS(prod.get("pz.grs")==null ? false :prod.get("pz.grs").equals("t"));

			String uso = (String) prod.get("ap.uso");
			//System.out.println("uso:" + uso);
			if(uso.toLowerCase(Locale.ROOT).contains("t")){
				row.setInUso(new SimpleBooleanProperty(true));
			}
			ImageColumnProperty imgE = new ImageColumnProperty();
			ImageView img = new ImageView();
			img.setImage(new Image("img/edit_item.png"));
			img.setFitWidth(20);
			img.setFitHeight(20);
			imgE.set(img);
			row.setEdit(imgE);
			
			al_row.add(row);
		}
		jt_view.setItems(FXCollections.observableArrayList(al_row));
		
	}
	
	public static ArrayList<TreeMap<String, String>> getListaProdottiZDHC(String s_data_start,String s)
	{
		/*StringBuilder sql_select = new StringBuilder(
				"SELECT ap.uso,ap.codice, ap.nome, f.nome, f.codice , pz.livello_zdhc,pz.vincolo, pz.gots, pz.grs "+
						"FROM prodotti_uso_cc cc " +
						"INNER JOIN archivio_prodotti2fornitore ap2f ON ap2f.codice_prodotto = cc.id_prodotto AND ap2f.codice_fornitore = cc.codice_fornitore "+
						"INNER JOIN archivio_prodotti ap ON ap.codice = ap2f.codice_prodotto  " +
						"INNER JOIN fornitore f  ON  ap2f.codice_fornitore = f.codice " +
						"LEFT JOIN prodotti_zdhc pz on ap.codice = pz.codice_prodotto and f.codice = pz.codice_fornitore "
		);*/
		StringBuilder sql_select = new StringBuilder(
				"SELECT ap.uso,ap.codice, ap.nome, f.nome, f.codice , pz.livello_zdhc,pz.vincolo, pz.gots, pz.grs "+
						" FROM archivio_prodotti ap " +
						" INNER JOIN archivio_prodotti2fornitore ap2f ON ap2f.codice_prodotto = ap.codice "+
						" LEFT JOIN  prodotti_uso_cc cc ON cc.id_prodotto = ap2f.codice_prodotto  AND ap2f.codice_fornitore = cc.codice_fornitore " +
						" INNER JOIN fornitore f  ON  ap2f.codice_fornitore = f.codice " +
						" LEFT JOIN prodotti_zdhc pz on ap.codice = pz.codice_prodotto and f.codice = pz.codice_fornitore "
		);
		//sql_select.append("WHERE ap.data_inserimento > '" + s_data_start + "'   ");
		// MG  archivio_prodotti2fornitore   
		sql_select.append("WHERE  f.attivo='t' AND ap2f.attivo = 't' " );
		if (s != null && !s.isEmpty()){
			sql_select.append(" AND ap.codice like '%" + s.toUpperCase()  +  "%'");
			sql_select.append(" OR ap.nome like '%" + s.toUpperCase()  +  "%'");
		}
		sql_select.append(" GROUP BY ap.codice,ap.nome,f.nome ,f.codice, pz.livello_zdhc,pz.vincolo,  pz.gots, pz.grs  ");
		sql_select.append(" ORDER BY ap.uso DESC,ap.codice, ap.nome, f.nome" );
		
		try
		{
			ConnessionePG con = new ConnessionePG(dbTifas);
			ArrayList<TreeMap<String, String>> al_res = con.getResultAlTm(sql_select.toString());
			con.close();
			return al_res;
		}
		catch (SQLException e)
		{
			e.printStackTrace();
			netLogger.addLogString("Errore nel metodo getListaProdottiZDHC in ProdottiZhdcController ");
			netLogger.addExceptionLogString(LogType.SQL_EXC, e, sql_select.toString());
			return null;
		}
	}
	
	@FXML
	private void aggiornaBtnClick(MouseEvent mouseEvent)
	{
		initTableProdotti();
		fillTable(getListaProdottiZDHC(s_data_start,null));
		//getListaOrdini();
	}
	
}