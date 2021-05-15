package frasi_rischio;

import cucinacolorigestione.CucinaColoriGestione;
import device.utils.CustomLogger;
import frasi_rischio.beans.FR_Frasi;
import frasi_rischio.query.FR_GestioneQ;
import frasi_rischio.trow.FR_GestioneFrasiTRow;
import frasi_rischio.trow.FR_GestioneProdTRow;
import javafx.application.Platform;
import javafx.beans.value.ObservableValueBase;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import metodiFX.jfx.beans.ImageColumnProperty;
import metodiFX.utils.DialogCreator;
import metodiFX.utils.LoadingWindow;
import sing.FR_Sing;
import sing.FornitoreSing;
import sing.ListaProdottiSing;
import utils.CustomDialogCreator;

import javax.swing.*;
import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.ResourceBundle;
import java.util.TreeMap;

public class FR_GestioneController implements Initializable
{
	private final DialogCreator dialogCreator = DialogCreator.getInstance();
	private final FornitoreSing fornitoreSing = FornitoreSing.getInstance(false);
	private final ListaProdottiSing listaProdottiSing = ListaProdottiSing.getInstance();
	private FR_Sing frSing = FR_Sing.getInstance(true);
	
	@FXML
	private ComboBox<String> jcbTipoFrase;
	@FXML
	private TableView<FR_GestioneFrasiTRow> jtViewFrasi;
	@FXML
	private TableColumn<FR_GestioneFrasiTRow, String> colFraseCodice;
	@FXML
	private TableColumn<FR_GestioneFrasiTRow, String> colFraseDescrizione;
	@FXML
	private TableColumn<FR_GestioneFrasiTRow, ImageView> colFraseEdit;
	@FXML
	private TableColumn<FR_GestioneFrasiTRow, ImageView> colFraseDelete;
	@FXML
	private TableView<FR_GestioneProdTRow> jtViewProd;
	@FXML
	private TableColumn<FR_GestioneProdTRow, String> colProdCodice;
	@FXML
	private TableColumn<FR_GestioneProdTRow, String> colProdNome;
	@FXML
	private TableColumn<FR_GestioneProdTRow, String> colProdFornitore;
	@FXML
	private TableColumn<FR_GestioneProdTRow, String> colProdFrasi;
	@FXML
	private TableColumn<FR_GestioneProdTRow, ImageView> colProdEdit;
	@FXML
	private Button jbNew;
	@FXML
	private ImageView imgNewTipo;
	
	@Override
	public void initialize(URL location, ResourceBundle resources)
	{
		initCBoxFrasi();
		initTableFrasi();
		initTableProd();
		
		jbNew.setDisable(true);
	}
	
	private void initCBoxFrasi()
	{
		jcbTipoFrase.getItems().clear();
		jcbTipoFrase.getItems().add("");
		
		for (String frase : frSing.getListaFrasi().keySet())
			jcbTipoFrase.getItems().add(frase);
		
		jcbTipoFrase.getSelectionModel().select(0);
	}
	
	private void initTableFrasi()
	{
		jtViewFrasi.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);
		jtViewFrasi.getSelectionModel().setCellSelectionEnabled(true);
		jtViewFrasi.getItems().clear();
		
		colFraseCodice.setCellValueFactory(item -> item.getValue().codiceProperty());
		colFraseDescrizione.setCellValueFactory(item -> item.getValue().descrizioneProperty());
		colFraseDescrizione.setCellFactory((TableColumn<FR_GestioneFrasiTRow, String> param) ->
		{
			TableCell<FR_GestioneFrasiTRow, String> cell = new TableCell<>();
			Text text = new Text();
			
			cell.setGraphic(text);
			cell.setPrefHeight(Control.USE_COMPUTED_SIZE);
			text.wrappingWidthProperty().bind(colFraseDescrizione.widthProperty());
			text.textProperty().bind(cell.itemProperty());
			
			return cell;
		});
		colFraseEdit.setCellValueFactory((TableColumn.CellDataFeatures<FR_GestioneFrasiTRow, ImageView> param) ->
				new ObservableValueBase<ImageView>()
				{
					@Override
					public ImageView getValue()
					{
						return param.getValue().getEdit() != null ? param.getValue().getEdit().get() : null;
					}
				}
		);
		colFraseDelete.setCellValueFactory((TableColumn.CellDataFeatures<FR_GestioneFrasiTRow, ImageView> param) ->
				new ObservableValueBase<ImageView>()
				{
					@Override
					public ImageView getValue()
					{
						return param.getValue().getDelete() != null ? param.getValue().getDelete().get() : null;
					}
				}
		);
	}
	
	private void initTableProd()
	{
		jtViewProd.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);
		jtViewProd.getSelectionModel().setCellSelectionEnabled(true);
		jtViewProd.getItems().clear();
		
		colProdCodice.setCellValueFactory(item -> item.getValue().codiceProperty());
		colProdNome.setCellValueFactory(item -> item.getValue().nomeProperty());
		colProdFornitore.setCellValueFactory(item -> item.getValue().fornitoreProperty());
		colProdFrasi.setCellValueFactory(item -> item.getValue().frasiProperty());
		colProdFrasi.setCellFactory((TableColumn<FR_GestioneProdTRow, String> param) ->
		{
			TableCell<FR_GestioneProdTRow, String> cell = new TableCell<>();
			Text text = new Text();
			
			cell.setGraphic(text);
			cell.setPrefHeight(Control.USE_COMPUTED_SIZE);
			text.wrappingWidthProperty().bind(colProdFrasi.widthProperty());
			text.textProperty().bind(cell.itemProperty());
			
			return cell;
		});
		colProdEdit.setCellValueFactory((TableColumn.CellDataFeatures<FR_GestioneProdTRow, ImageView> param) ->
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
	private void jcbTipoFraseItemChange(ActionEvent actionEvent)
	{
		String sel_frase = jcbTipoFrase.getSelectionModel().getSelectedItem();
		
		jbNew.setDisable(true);
		
		if (sel_frase == null)
			return;
		
		jtViewProd.getItems().clear();
		
		ArrayList<FR_Frasi> al_frasi = frSing.getListaFrasiByTipo(sel_frase);
		
		al_frasi.sort(Comparator.comparing(FR_Frasi::getCodice));
		
		ArrayList<FR_GestioneFrasiTRow> al_row = new ArrayList<>();
		
		for (FR_Frasi frase : al_frasi)
		{
			if (!frase.isAttivo())
				continue;
			
			FR_GestioneFrasiTRow row = new FR_GestioneFrasiTRow();
			
			row.setCodice(frase.getCodice());
			row.setDescrizione(frase.getNota());
			
			ImageColumnProperty imgE = new ImageColumnProperty();
			ImageView img = new ImageView();
			
			img.setImage(new Image("img/edit_item.png"));
			img.setFitWidth(20);
			img.setFitHeight(20);
			imgE.set(img);
			
			row.setEdit(imgE);
			
			ImageColumnProperty imgD = new ImageColumnProperty();
			ImageView img_del = new ImageView();
			
			img_del.setImage(new Image("img/remove_item.png"));
			img_del.setFitWidth(20);
			img_del.setFitHeight(20);
			imgD.set(img_del);
			
			row.setDelete(imgD);
			
			al_row.add(row);
		}
		
		jtViewFrasi.setItems(FXCollections.observableArrayList(al_row));
		
		if (!al_row.isEmpty())
			jbNew.setDisable(false);
	}
	
	@FXML
	private void jtViewFrasiClick(MouseEvent mouseEvent)
	{
		if (jtViewFrasi.getSelectionModel().getSelectedCells().isEmpty())
			return;
		
		TablePosition sel_pos = jtViewFrasi.getSelectionModel().getSelectedCells().get(0);
		
		if (sel_pos == null)
			return;
		
		FR_GestioneFrasiTRow sel_row = jtViewFrasi.getSelectionModel().getSelectedItem();
		
		if (sel_pos.getColumn() == 2)
		{
			String descr_new = dialogCreator.showInputDialog("",
					"Inserisci la nuova descrizione della frase", "");
			
			if (descr_new == null || descr_new.trim().isEmpty())
				return;
			
			descr_new = descr_new.trim();
			
			String finalDescr_new = descr_new;
			JFrame loadingWindow = new LoadingWindow().getInitWindow();
			Platform.runLater(() ->
			{
				if (!FR_GestioneQ.updateNotaFrase(sel_row.getCodice(), finalDescr_new))
				{
					loadingWindow.dispose();
					dialogCreator.showAlertDialog("Errore",
							"Errore durante la modifica della descrizione della frase selezionata",
							"", Alert.AlertType.ERROR);
					
					return;
				}
				
				frSing = FR_Sing.getInstance(true);
				loadingWindow.dispose();
				
				jcbTipoFraseItemChange(null);
			});
		}
		else if (sel_pos.getColumn() == 3)
		{
			Boolean b_res_del = dialogCreator.showConfirmDialog("",
					"Sei sicuro di voler eliminare la frase selezionata?", "");
			
			if (b_res_del == null || !b_res_del)
				return;
			
			JFrame loadingWindow = new LoadingWindow().getInitWindow();
			Platform.runLater(() ->
			{
				if (!FR_GestioneQ.deleteFrase(sel_row.getCodice()))
				{
					loadingWindow.dispose();
					dialogCreator.showAlertDialog("Errore",
							"Errore durante l'eliminazione della frase selezionata",
							"", Alert.AlertType.ERROR);
					
					return;
				}
				
				frSing = FR_Sing.getInstance(true);
				loadingWindow.dispose();
				
				jcbTipoFraseItemChange(null);
			});
		}
		else
		{
			ArrayList<String> al_prod = frSing.getListaProdottiByFrase(sel_row.getCodice());
			ArrayList<FR_GestioneProdTRow> al_row = new ArrayList<>();
			
			for (String prodFor : al_prod)
			{
				FR_GestioneProdTRow row = new FR_GestioneProdTRow();
				
				row.setCodice(prodFor.split("\\.")[0]);
				row.setFornitore(fornitoreSing.getFornitoreByCodice(prodFor.split("\\.")[1]).getNome());
				row.setNome(listaProdottiSing.getProdottoByCodici(row.getCodice(), prodFor.split("\\.")[1]).getNome());
				
				ArrayList<FR_Frasi> al_frasi = frSing.getListaFrasiByCodici(row.getCodice(), prodFor.split("\\.")[1]);
				String frasi = "";
				
				for (FR_Frasi fr_frasi : al_frasi)
				{
					if (frasi.isEmpty())
						frasi = fr_frasi.getCodice();
					else
						frasi += ", " + fr_frasi.getCodice();
				}
				
				row.setFrasi(frasi);
				
				ImageColumnProperty imgE = new ImageColumnProperty();
				ImageView img = new ImageView();
				
				img.setImage(new Image("img/edit_item.png"));
				img.setFitWidth(20);
				img.setFitHeight(20);
				imgE.set(img);
				
				row.setEdit(imgE);
				
				al_row.add(row);
			}
			
			jtViewProd.setItems(FXCollections.observableArrayList(al_row));
		}
	}
	
	@FXML
	private void jtViewProdClick(MouseEvent mouseEvent)
	{
		if (jtViewProd.getSelectionModel().getSelectedCells().isEmpty())
			return;
		
		TablePosition sel_pos = jtViewProd.getSelectionModel().getSelectedCells().get(0);
		
		if (sel_pos == null)
			return;
		
		if (sel_pos.getColumn() != 4)
			return;
		
		FR_GestioneProdTRow sel_row = jtViewProd.getSelectionModel().getSelectedItem();
		
		if (sel_row == null)
			return;
		
		try
		{
			FXMLLoader loader = new FXMLLoader(CucinaColoriGestione.class.getResource("FR_InserisciFrasi.fxml"));
			Parent root = loader.load();
			FR_InserisciFrasiController controller = loader.getController();
			
			controller.initView(sel_row.getCodice(), fornitoreSing.getFornitoreByNome(sel_row.getFornitore()).getCodice());
			
			Scene scene = new Scene(root);
			Stage stage_new = new Stage();
			
			stage_new.setScene(scene);
			stage_new.setResizable(false);
			stage_new.centerOnScreen();
			stage_new.showAndWait();
			
			frSing = FR_Sing.getInstance(true);
			jtViewFrasiClick(null);
		}
		catch (IOException ex)
		{
			ex.printStackTrace();
			CustomLogger.getInstance("CucinaColoriGestione").addLogString("Errore nel metodo jtViewProdClick in FR_GestioneController");
			CustomLogger.getInstance("CucinaColoriGestione").addIOExceptionLog(ex,"");
		}
	}
	
	@FXML
	private void jbNewClick(MouseEvent mouseEvent)
	{
		TreeMap<String, String> tm_new_frase = CustomDialogCreator.showNewFraseDialog("", "Inserimento nuova frase",
				jcbTipoFrase.getSelectionModel().getSelectedItem().replace("frase ", "").trim());
		
		if (tm_new_frase.isEmpty())
			return;
		
		if (!isTmEmpty(tm_new_frase))
		{
			if (!tm_new_frase.get("codice").trim().toUpperCase().startsWith(
					jcbTipoFrase.getSelectionModel().getSelectedItem().replace("frase ", "").trim()))
			{
				dialogCreator.showAlertDialog("Attenzione",
						"Il codice inserito non appartiene alla famaglia di frasi selezionate",
						"", Alert.AlertType.WARNING);
				
				return;
			}
			
			ArrayList<FR_Frasi> al_frasi = frSing.getListaFrasiByTipo(jcbTipoFrase.getSelectionModel().getSelectedItem());
			
			for (FR_Frasi frase : al_frasi)
				if (frase.getCodice().equals(tm_new_frase.get("codice").trim().toUpperCase()))
				{
					dialogCreator.showAlertDialog("Attenzione",
							"Il codice inserito è già presente nella lista delle frasi",
							"", Alert.AlertType.WARNING);
					
					return;
				}
			
			JFrame loadingWindow = new LoadingWindow().getInitWindow();
			Platform.runLater(() ->
			{
				boolean b_res_insert = FR_GestioneQ.insertNewFrase(jcbTipoFrase.getSelectionModel().getSelectedItem(),
						tm_new_frase.get("codice").trim().toUpperCase(), tm_new_frase.get("nota").trim());
				
				if (!b_res_insert)
				{
					loadingWindow.dispose();
					dialogCreator.showAlertDialog("Errore",
							"Errore durante l'inserimento della nuova frase di rischio",
							"", Alert.AlertType.ERROR);
					
					return;
				}
				
				frSing = FR_Sing.getInstance(true);
				loadingWindow.dispose();
				
				jcbTipoFraseItemChange(null);
			});
		}
	}
	
	private boolean isTmEmpty(TreeMap<String, String> tm_input)
	{
		for (String value : tm_input.values())
			if (value.trim().isEmpty())
				return true;
		
		return false;
	}
	
	@FXML
	private void imgNewTipoClick(MouseEvent mouseEvent)
	{
		try
		{
			FXMLLoader loader = new FXMLLoader(CucinaColoriGestione.class.getResource("FR_GestioneNewType.fxml"));
			Parent root = loader.load();
			Scene scene = new Scene(root);
			Stage stage_new = new Stage();
			
			stage_new.setScene(scene);
			stage_new.setResizable(false);
			stage_new.centerOnScreen();
			stage_new.showAndWait();
			
			JFrame loadingWindow = new LoadingWindow().getInitWindow();
			Platform.runLater(() ->
			{
				frSing = FR_Sing.getInstance(true);
				loadingWindow.dispose();
			});
			
			initCBoxFrasi();
			jcbTipoFrase.getSelectionModel().select(0);
			jbNew.setDisable(true);
		}
		catch (IOException ex)
		{
			ex.printStackTrace();
			CustomLogger.getInstance("CucinaColoriGestione").addLogString("Errore nel metodo imgNewTipoClick in FR_GestioneController");
			CustomLogger.getInstance("CucinaColoriGestione").addIOExceptionLog(ex,"");
		}
	}
}