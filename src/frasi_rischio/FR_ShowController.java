package frasi_rischio;

import cucinacolorigestione.CucinaColoriGestione;
import device.utils.CustomLogger;
import device.utils.ScreenUtils;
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
import my.metodi.MachineConfig;
import my.metodi.Metodi;
import sing.FR_Sing;

import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.ResourceBundle;

public class FR_ShowController implements Initializable
{
	private FR_Sing sing = FR_Sing.getInstance();
	private String codice_prodotto = "";
	private String codice_fornitore = "";
	private Metodi met = new Metodi();
	private MachineConfig mc = MachineConfig.getInstanceData();
	private DialogCreator dialogCreator = DialogCreator.getInstance();
	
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
			dialogCreator.showAlertDialog("",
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
				String nota = "";
				
				if (!frase.isAttivo())
					nota_def += " (Non più in vigore)";
				
				ArrayList<String> al_split = met.splitLineText(nota_def, 400);
				
				for (int i = 0; i < al_split.size(); i++)
				{
					if (i == 0)
						nota += al_split.get(i);
					else
						nota += "\n" + al_split.get(i);
				}
				
				row.setNota(nota);
				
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
			
			if (!ScreenUtils.getInstance().isFXMLWindowSizeOk(stage_new))
			{
				boolean b_res = dialogCreator.showConfirmDialog("Attenzione",
						"La finestra che si sta per aprire risulta\n" +
								"essere di dimensioni maggiori a quelle del proprio schermo.\n" +
								"Vuoi procedere lo stesso?",
						"", "Si", "No");
				
				if (!b_res)
					return;
			}
			
			stage_new.showAndWait();
			
			sing.reload();
			sing = FR_Sing.getInstance();
			
			initTable();
			setDatiTable();
		}
		catch (IOException ex)
		{
			ex.printStackTrace();
			CustomLogger.getInstance("CucinaColoriGestione").addIOExceptionLog(ex,"");
		}
	}
}