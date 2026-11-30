package tinture;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.value.ObservableValueBase;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.control.cell.TextFieldTableCell;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.util.Duration;
import metodiFX.jfx.beans.ImageColumnProperty;
import metodiFX.login.singleton.UserSing;
import metodiFX.utils.DialogCreator;
import metodiFX.utils.LoadingWindow;
import my.metodi.Metodi;
import my.metodi.MetodiAS;
import network.NetLogger;
import tinture.table_row.TINT_Ordine_TinturaTRow;
import tinture.query.TINT_Ordine_TinturaQ;


import javax.swing.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Map;
import java.util.TreeMap;

public class TINT_Ordine_TinturaController
{
	private final MetodiAS metAS = new MetodiAS();
	private final Metodi met = new Metodi();
	private final NetLogger netLogger = NetLogger.getInstance();
	private final UserSing userSing = UserSing.getInstance(false, "");
	private final String uLog =  userSing.getUtenteLoggato().getUsername();
	private final ObjectProperty<TableRow<TINT_Ordine_TinturaTRow>> lastSelectedRow = new SimpleObjectProperty<>();

	@FXML
	private TableView<TINT_Ordine_TinturaTRow> jtViewData;
	@FXML
	private TableColumn<TINT_Ordine_TinturaTRow, String> colCarica;
	@FXML
	private TableColumn<TINT_Ordine_TinturaTRow, String> colIdTint;
	@FXML
	private TableColumn<TINT_Ordine_TinturaTRow, String> colCliente;
	@FXML
	private TableColumn<TINT_Ordine_TinturaTRow, String> colDispo;
	@FXML
	private TableColumn<TINT_Ordine_TinturaTRow, String> colArticolo;
	@FXML
	private TableColumn<TINT_Ordine_TinturaTRow, String> colColore;
	@FXML
	private TableColumn<TINT_Ordine_TinturaTRow, String> colBagno;
	@FXML
	private TableColumn<TINT_Ordine_TinturaTRow, String> colMetri;
	@FXML
	private TableColumn<TINT_Ordine_TinturaTRow, String> colRicetta;
	@FXML
	private TableColumn<TINT_Ordine_TinturaTRow, String> colOrdine;
	@FXML
	private TableColumn<TINT_Ordine_TinturaTRow, ImageView>  colUffTint;
	@FXML
	private TableColumn<TINT_Ordine_TinturaTRow, String>  colDataUffTint;
	@FXML
	private TableColumn<TINT_Ordine_TinturaTRow, ImageView> colPesatura;
	@FXML
	private TableColumn<TINT_Ordine_TinturaTRow, ImageView>  colSciogli;
	
	@FXML
	private Button jb_Aggiorna;
	
	public void initialize()
	{
		initTable();
		caricaDati();
		
		Timeline updateWorker = new Timeline(new KeyFrame(Duration.minutes(60),
				event ->
				{
					JFrame loadingWindow = new LoadingWindow().getInitWindow();
					Platform.runLater(() ->
					{
						caricaDati();
						loadingWindow.dispose();
					});
				}));
		updateWorker.setCycleCount(Timeline.INDEFINITE);
		updateWorker.play();
		
		Platform.runLater(() -> jtViewData.getScene().getWindow().setOnHiding((event) -> updateWorker.stop()));
	}
	

	
	private void initTable()
	{
		jtViewData.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);
		jtViewData.getItems().clear();
		

		colCarica.setCellValueFactory(item -> item.getValue().getCaricaProp());
		colCliente.setCellValueFactory(item -> item.getValue().getClienteProp());
		colDispo.setCellValueFactory(item -> item.getValue().getDispoProp());
		colArticolo.setCellValueFactory(item -> item.getValue().getArticoloProp());
		colColore.setCellValueFactory(item -> item.getValue().getColoreProp());
		colBagno.setCellValueFactory(item -> item.getValue().getBagnoProp());
		colMetri.setCellValueFactory(item -> item.getValue().getMetriProp());
		colRicetta.setCellValueFactory(item -> item.getValue().getRicettaProp());
		colIdTint.setCellValueFactory(item -> item.getValue().getId_TintProp());
		colDataUffTint.setCellValueFactory(item -> item.getValue().getDataUffTintProp());
		colOrdine.setCellValueFactory(new PropertyValueFactory<>("ordine"));
		colOrdine.setCellFactory(TextFieldTableCell.forTableColumn());
		colOrdine.setOnEditCommit((TableColumn.CellEditEvent<TINT_Ordine_TinturaTRow, String> event) ->
		{
			((TINT_Ordine_TinturaTRow) event.getTableView().getItems().get(event.getTablePosition().getRow())).setOrdine(event.getNewValue());
			TINT_Ordine_TinturaTRow row = jtViewData.getItems().get(event.getTablePosition().getRow());
			TINT_Ordine_TinturaQ.modificaOrdine(row, uLog);
		});
		colUffTint.setCellValueFactory((TableColumn.CellDataFeatures<TINT_Ordine_TinturaTRow, ImageView> param) ->
				new ObservableValueBase<ImageView>()
				{
					@Override
					public ImageView getValue()
					{
						return param.getValue().getImgUffTint() != null ? param.getValue().getImgUffTint().get() : null;
					}
				}
		);
		colPesatura.setCellValueFactory((TableColumn.CellDataFeatures<TINT_Ordine_TinturaTRow, ImageView> param) ->
				new ObservableValueBase<ImageView>()
				{
					@Override
					public ImageView getValue()
					{
						return param.getValue().getImgPesatura() != null ? param.getValue().getImgPesatura().get() : null;
					}
				}
		);
		colSciogli.setCellValueFactory((TableColumn.CellDataFeatures<TINT_Ordine_TinturaTRow, ImageView> param) ->
				new ObservableValueBase<ImageView>()
				{
					@Override
					public ImageView getValue()
					{
						return param.getValue().getIimgSciogli() != null ? param.getValue().getIimgSciogli().get() : null;
					}
				}
		);
		jtViewData.setRowFactory(TableView ->
		{
			TableRow<TINT_Ordine_TinturaTRow> row = new TableRow<>();
			row.selectedProperty().addListener((obs, wasSelected, isNowSelected) ->
			{
				if (isNowSelected)
					lastSelectedRow.set(row);
			});
			return row;
		});
	}
	
	@FXML
	private void caricaDati()
	{

		
		JFrame loadingWindow = new LoadingWindow().getInitWindow();
		Platform.runLater(() ->
		{
			ArrayList<TINT_Ordine_TinturaTRow> al_row = new ArrayList<>();
			ArrayList<String> reparti = new ArrayList<>();
			reparti.add("'jigger'");
			reparti.add("'fs'");
			ArrayList<TreeMap<String, String>> al_res = TINT_Ordine_TinturaQ.getDati(reparti);
			
			if (al_res == null)
			{
				loadingWindow.dispose();
				jtViewData.getItems().clear();
				DialogCreator.showAlertDialog("Errore",
						"Errore durante il caricamento dei dati",
						"", Alert.AlertType.ERROR);
				return;
			}
			
			TreeMap<String, ArrayList<TreeMap<String, String>>> hm_cariche = new TreeMap<>();
			TreeMap<Integer, String> hm_cariche_ordinamento = new TreeMap<>();
			
			for (int i = 0; i < al_res.size(); i++)
			{
				TreeMap<String, String> tm_res = al_res.get(i);
				String s_carica = tm_res.get("cc.cartellino");
				
				if (hm_cariche.containsKey(s_carica))
				{
					ArrayList<TreeMap<String, String>> lista_temp = hm_cariche.get(s_carica);
					lista_temp.add(tm_res);
					hm_cariche.replace(s_carica, lista_temp);
					hm_cariche_ordinamento.replace(i, s_carica);
				}
				else
				{
					ArrayList<TreeMap<String, String>> lista_temp = new ArrayList<>();
					lista_temp.add(tm_res);
					hm_cariche.put(s_carica, lista_temp);
					hm_cariche_ordinamento.put(i, s_carica);
				}
			}
			
			for (Map.Entry<Integer, String> entry : hm_cariche_ordinamento.entrySet())
			{
				String s_carica = entry.getValue();
				ArrayList<TreeMap<String, String>> al_temp = hm_cariche.get(s_carica);
				StringBuilder s_dispo = new StringBuilder();
				StringBuilder s_art = new StringBuilder();
				StringBuilder s_colore = new StringBuilder();
				
				if (al_temp.size() > 1)
				{
					for (TreeMap<String, String> ht : al_temp)
					{
						if (s_dispo.length() == 0)
							s_dispo = new StringBuilder(ht.get("disp.numero"));
						else
							s_dispo.append("\n").append(ht.get("disp.numero"));
						
						if (s_art.length() == 0)
							s_art = new StringBuilder(ht.get("art.nome_tintoria"));
						else
							s_art.append("\n").append(ht.get("art.nome_tintoria"));
						
						if (s_colore.length() == 0)
							s_colore = new StringBuilder(ht.get("col.colore"));
						else
							s_colore.append("\n").append(ht.get("col.colore"));
						
						
						if (ht.get("col.descrizione") != null && !ht.get("col.descrizione").isEmpty())
							s_colore.append(" - ").append(ht.get("col.descrizione"));
					}
				}
				else
				{
					TreeMap<String, String> ht = al_temp.get(0);
					
					s_dispo = new StringBuilder(ht.get("disp.numero"));
					s_art = new StringBuilder(ht.get("art.nome_tintoria"));
					s_colore = new StringBuilder(ht.get("col.colore"));
					
					if (ht.get("col.descrizione") != null && !ht.get("col.descrizione").isEmpty())
						s_colore.append(" - ").append(ht.get("col.descrizione"));
				}
				
				TreeMap<String, String> ht = al_temp.get(0);
				String s_metri = ht.get("lt.metri");
				
				if (s_metri == null)
				{
					s_metri = ht.get("cc.metri");
					
					if (s_metri == null || s_metri.isEmpty() || s_metri.equals("0"))
						s_metri = ht.get("cc.metri_as");
				}
				
				String ts_ricetta_jigger = ht.get("ltp.ts_ricetta_jigger");
				String ts_ricetta_pesatura = ht.get("ltp.ts_ricetta_pesatura");
				String ts_ricetta_scioglitura =  ht.get("ltp.ts_ricetta_scioglitura");
				
				TINT_Ordine_TinturaTRow row = new TINT_Ordine_TinturaTRow();
				
				if(ts_ricetta_jigger != null ){
					ImageColumnProperty imgC = new ImageColumnProperty();
					ImageView img = new ImageView();
					
					img.setImage(new Image("img/giac_ok.png"));
					img.setFitWidth(20);
					img.setFitHeight(20);
					imgC.set(img);
					
					ts_ricetta_jigger = ""+ ts_ricetta_jigger.split("\\.")[0];
					row.setDataUffTint(LocalDateTime.parse(ts_ricetta_jigger, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")).format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss")));
					
					row.setImgUffTint(imgC);
				}
				
				if(ts_ricetta_pesatura != null ){
					ImageColumnProperty imgC = new ImageColumnProperty();
					ImageView img = new ImageView();
					
					img.setImage(new Image("img/giac_ok.png"));
					img.setFitWidth(20);
					img.setFitHeight(20);
					imgC.set(img);
					
					row.setImgPesatura(imgC);
				}
				
				if(ts_ricetta_scioglitura != null ){
					ImageColumnProperty imgC = new ImageColumnProperty();
					ImageView img = new ImageView();
					
					img.setImage(new Image("img/giac_ok.png"));
					img.setFitWidth(20);
					img.setFitHeight(20);
					imgC.set(img);
					
					row.setImgSciogli(imgC);
				}

				
				row.setBarcode(Integer.parseInt(ht.get("disp.id")));
				row.setNum_prog(Integer.parseInt(ht.get("col.num_prog")));
				row.setId_tint(ht.get("lt.id_tintura"));
				row.setCarica(ht.get("cc.cartellino"));
				row.setCliente(metAS.clienteFromAS(ht.get("disp.cliente")));
				row.setDispo(s_dispo.toString());
				row.setColore(s_colore.toString());
				row.setArticolo(s_art.toString());
				row.setMetri(met.formatNumber(Integer.parseInt(s_metri)));
				row.setBagno(ht.get("c.bagno"));
				row.setRicetta(ht.get("lt.id_ricetta"));
				row.setOrdine(ht.get("ltp.ordine"));
				
				al_row.add(row);
			}
			
			jtViewData.setItems(FXCollections.observableArrayList(al_row));
			loadingWindow.dispose();
		});
	}
	
	@FXML
	private void aggiornaBtnClick(MouseEvent event)
	{
		
		JFrame loadingWindow = new LoadingWindow().getInitWindow();
		Platform.runLater(() ->
		{
			caricaDati();
			loadingWindow.dispose();
			
		});
		
	}
	
}
