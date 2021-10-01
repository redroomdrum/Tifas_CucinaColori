package frasi_rischio;

import cucinacolorigestione.CucinaColoriGestione;
import device.utils.CustomLogger;
import frasi_rischio.beans.FR_Frasi;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;
import jfx_table_row.FrasiRischioTRow;
import metodiFX.login.beans.UserData;
import metodiFX.login.singleton.UserSing;
import metodiFX.utils.DialogCreator;
import my.metodi.Metodi;
import network.NetLogger;
import network.beans.LogType;
import sing.FR_Sing;

import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.ResourceBundle;

public class FR_ShowController implements Initializable
{
	private FR_Sing sing = FR_Sing.getInstance(false);
	private String codice_prodotto = "";
	private String codice_fornitore = "";
	private final Metodi met = new Metodi();
	
	@FXML
	private Button jb_modifica;
	@FXML
	private TableView<FrasiRischioTRow> jt_view;
	@FXML
	private TableColumn<FrasiRischioTRow, String> colCodice;
	@FXML
	private TableColumn<FrasiRischioTRow, String> colTipo;
	@FXML
	private TableColumn<FrasiRischioTRow, String> colNota;
	
	@Override
	public void initialize(URL url, ResourceBundle rb) { }
	
	public void initView(String codice_prodotto, String fornitore)
	{
		this.codice_prodotto = codice_prodotto;
		this.codice_fornitore = fornitore;
		
		UserData utente = UserSing.getInstance(false, "").getUtenteLoggato();
		
		if (utente.getIdGruppo() == 0 ||
				utente.getIdGruppo() == 1 ||
				utente.getIdGruppo() == 2 ||
				utente.getIdGruppo() == 3 ||
				utente.getIdGruppo() == 5 ||
				utente.getIdGruppo() == 9)
			jb_modifica.setVisible(false);
		
		initTable();
		setDatiTable();
	}
	
	private void initTable()
	{
		jt_view.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);
		jt_view.getItems().clear();
		
		colCodice.setCellValueFactory(new PropertyValueFactory<>("codice"));
		colTipo.setCellValueFactory(new PropertyValueFactory<>("tipo"));
		colNota.setCellValueFactory(new PropertyValueFactory<>("nota"));
	}
	
	private void setDatiTable()
	{
		ArrayList<FR_Frasi> al_frasi = sing.getListaFrasiByCodici(codice_prodotto,
				codice_fornitore);
		
		if (al_frasi == null)
			DialogCreator.showAlertDialog("",
					"Non sono presenti frasi di rischio associate al prodotto selezionato",
					"", Alert.AlertType.WARNING);
		else
		{
			ArrayList<FrasiRischioTRow> al_data = new ArrayList<>();
			
			for (FR_Frasi frase : al_frasi)
			{
				FrasiRischioTRow row = new FrasiRischioTRow();
				
				row.setCodice(frase.getCodice());
				row.setTipo(frase.getTipo());
				
				String nota_def = frase.getNota();
				StringBuilder nota = new StringBuilder();
				
				if (!frase.isAttivo())
					nota_def += " (Non più in vigore)";
				
				ArrayList<String> al_split = met.splitLineText(nota_def, 400);
				
				for (int i = 0; i < al_split.size(); i++)
				{
					if (i == 0)
						nota.append(al_split.get(i));
					else
						nota.append("\n").append(al_split.get(i));
				}
				
				row.setNota(nota.toString());
				
				al_data.add(row);
			}
			
			ObservableList<FrasiRischioTRow> data = FXCollections.observableArrayList(al_data);
			
			jt_view.setItems(data);
		}
	}
	
	@FXML
	private void modificaBtnClick(MouseEvent event)
	{
		try
		{
			FXMLLoader loader = new FXMLLoader(CucinaColoriGestione.class.getResource("FR_InserisciFrasi.fxml"));
			Parent root = loader.load();
			FR_InserisciFrasiController controller = loader.getController();
			
			controller.initView(codice_prodotto, codice_fornitore);
			
			Scene scene = new Scene(root);
			Stage stage_new = new Stage();
			
			stage_new.setScene(scene);
			stage_new.setResizable(false);
			stage_new.centerOnScreen();
			stage_new.showAndWait();
			
			sing = FR_Sing.getInstance(true);
			
			initTable();
			setDatiTable();
		}
		catch (IOException ex)
		{
			ex.printStackTrace();
			NetLogger.getInstance().addLogString("Errore nel metodo modificaBtnClick in FR_ShowController");
			NetLogger.getInstance().addExceptionLogString(LogType.IO_EXC, ex, "FR_InserisciFrasi.fxml");
		}
	}
}