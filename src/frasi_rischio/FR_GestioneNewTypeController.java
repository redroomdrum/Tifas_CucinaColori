package frasi_rischio;

import frasi_rischio.beans.FR_Frasi;
import frasi_rischio.beans.FR_GestioneNewTypeEnum;
import frasi_rischio.query.FR_GestioneQ;
import frasi_rischio.trow.FR_GestioneFrasiTRow;
import javafx.application.Platform;
import javafx.beans.value.ObservableValueBase;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.TextFieldTableCell;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;
import metodiFX.jfx.beans.ImageColumnProperty;
import metodiFX.utils.DialogCreator;
import metodiFX.utils.LoadingWindow;
import sing.FR_Sing;

import javax.swing.*;
import java.net.URL;
import java.util.ArrayList;
import java.util.ResourceBundle;

public class FR_GestioneNewTypeController implements Initializable
{
	private final DialogCreator dialogCreator = DialogCreator.getInstance();
	private final FR_Sing frSing = FR_Sing.getInstance(false);
	
	@FXML
	private TableView<FR_GestioneFrasiTRow> jtViewFrasi;
	@FXML
	private TableColumn<FR_GestioneFrasiTRow, String> colFraseCodice;
	@FXML
	private TableColumn<FR_GestioneFrasiTRow, String> colFraseDescrizione;
	@FXML
	private TableColumn<FR_GestioneFrasiTRow, ImageView> colFraseDelete;
	@FXML
	private ImageView imgNewFrase;
	@FXML
	private TextField jtfNewType;
	@FXML
	private Button jbConferma;
	@FXML
	private Button jbAnnulla;
	
	@Override
	public void initialize(URL location, ResourceBundle resources)
	{
		initTableFrasi();
	}
	
	private void initTableFrasi()
	{
		jtViewFrasi.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);
		jtViewFrasi.getSelectionModel().setCellSelectionEnabled(true);
		jtViewFrasi.getItems().clear();
		
		colFraseCodice.setCellValueFactory(item -> item.getValue().codiceProperty());
		colFraseCodice.setCellFactory(TextFieldTableCell.forTableColumn());
		colFraseCodice.setOnEditCommit((TableColumn.CellEditEvent<FR_GestioneFrasiTRow, String> event) ->
				jtViewFrasi.getItems().get(event.getTablePosition().getRow()).setCodice(event.getNewValue()));
		colFraseDescrizione.setCellValueFactory(item -> item.getValue().descrizioneProperty());
		colFraseDescrizione.setCellFactory(TextFieldTableCell.forTableColumn());
		colFraseDescrizione.setOnEditCommit((TableColumn.CellEditEvent<FR_GestioneFrasiTRow, String> event) ->
				jtViewFrasi.getItems().get(event.getTablePosition().getRow()).setDescrizione(event.getNewValue()));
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
	
	@FXML
	private void imgNewFraseClick(MouseEvent mouseEvent)
	{
		FR_GestioneFrasiTRow row = new FR_GestioneFrasiTRow();
		ImageColumnProperty imgD = new ImageColumnProperty();
		ImageView img_del = new ImageView();
		
		img_del.setImage(new Image("img/remove_item.png"));
		img_del.setFitWidth(20);
		img_del.setFitHeight(20);
		imgD.set(img_del);
		
		row.setDelete(imgD);
		
		jtViewFrasi.getItems().add(row);
		jtViewFrasi.getFocusModel().focus(new TablePosition<>(jtViewFrasi, jtViewFrasi.getItems().size() - 1, colFraseCodice));
		jtViewFrasi.requestFocus();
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
			jtViewFrasi.getItems().remove(sel_row);
	}
	
	@FXML
	private void jbConfermaClick(MouseEvent mouseEvent)
	{
		String frase_tipo = jtfNewType.getText().trim();
		
		if (frase_tipo.isEmpty())
		{
			dialogCreator.showAlertDialog("Attenzione",
					"Il tipo di frase risulta essere mancante",
					"", Alert.AlertType.WARNING);
			
			return;
		}
		
		if (!frSing.getListaFrasiByTipo("frase " + frase_tipo).isEmpty())
		{
			dialogCreator.showAlertDialog("Attenzione",
					"Esistono già delle frasi di tipo " + frase_tipo,
					"", Alert.AlertType.WARNING);
			
			return;
		}
		
		String tipo = "frase " + frase_tipo;
		FR_GestioneNewTypeEnum res_check = checkTableData();
		
		switch (res_check)
		{
			case DATA_OK:
				JFrame loadingWindow = new LoadingWindow().getInitWindow();
				Platform.runLater(() ->
				{
					for (FR_GestioneFrasiTRow row : jtViewFrasi.getItems())
						if (!row.getCodice().trim().isEmpty() && !row.getDescrizione().trim().isEmpty())
						{
							row.setCodice(row.getCodice().toUpperCase());
							
							if (isCodiceFraseEsistente(row.getCodice().trim()))
							{
								loadingWindow.dispose();
								dialogCreator.showAlertDialog("Attenzione",
										"Esiste già una frase con il codice " + row.getCodice().trim(),
										"", Alert.AlertType.WARNING);
								
								return;
							}
							
							if (!FR_GestioneQ.insertNewFrase(tipo, row.getCodice().trim(), row.getDescrizione().trim()))
							{
								loadingWindow.dispose();
								dialogCreator.showAlertDialog("Errore",
										"Errore durante l'inserimento delle nuove frasi di rischio",
										"", Alert.AlertType.ERROR);
								
								return;
							}
						}
					
					loadingWindow.dispose();
					dialogCreator.showAlertDialog("",
							"Frasi di rischio inserite correttamente",
							"", Alert.AlertType.INFORMATION);
					
					((Stage)jbConferma.getScene().getWindow()).close();
				});
				break;
			case NO_TABLE_DATA:
				dialogCreator.showAlertDialog("Attenzione",
						"Non è presente nessuna frase da porter inserire",
						"", Alert.AlertType.WARNING);
				break;
			case SOME_DATA_MISSING:
				dialogCreator.showAlertDialog("Attenzione",
						"Alcuni valori sono mancanti. Sia il codice sia la descrizione della frase sono obbligatori",
						"", Alert.AlertType.WARNING);
				break;
			default:
				break;
		}
	}
	
	private boolean isCodiceFraseEsistente(String codice)
	{
		for (ArrayList<FR_Frasi> al_frasi : frSing.getListaFrasi().values())
			for (FR_Frasi frase : al_frasi)
				if (frase.getCodice().equals(codice))
					return true;
				
		return false;
	}
	
	private FR_GestioneNewTypeEnum checkTableData()
	{
		if (jtViewFrasi.getItems().isEmpty())
			return FR_GestioneNewTypeEnum.NO_TABLE_DATA;
		
		int count_total_empty = 0;
		
		for (FR_GestioneFrasiTRow row : jtViewFrasi.getItems())
		{
			if (row.getCodice().trim().isEmpty() && row.getDescrizione().trim().isEmpty())
				count_total_empty++;
			else if (row.getCodice().trim().isEmpty() || row.getDescrizione().trim().isEmpty())
				return FR_GestioneNewTypeEnum.SOME_DATA_MISSING;
		}
		
		if (count_total_empty == jtViewFrasi.getItems().size())
			return FR_GestioneNewTypeEnum.NO_TABLE_DATA;
		
		return FR_GestioneNewTypeEnum.DATA_OK;
	}
	
	@FXML
	private void jbAnnullaClick(MouseEvent mouseEvent)
	{
		((Stage)jbAnnulla.getScene().getWindow()).close();
	}
}