package arrivi;

import arrivi.query.ArriviQ;
import fornitore.beans.Fornitore;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.MouseEvent;
import jfx_table_row.ArriviTRow;
import metodiFX.login.singleton.UserSing;
import metodiFX.utils.DialogCreator;
import metodiFX.utils.LoadingWindow;
import sing.FornitoreSing;

import javax.swing.*;
import java.net.URL;
import java.util.*;

public class ArriviController implements Initializable
{
	@FXML
	private Button jb_cerca;
	@FXML
	private DatePicker jdc_inizio;
	@FXML
	private DatePicker jdc_fine;
	@FXML
	private DatePicker jdc_ddt_inizio;
	@FXML
	private DatePicker jdc_ddt_fine;
	@FXML
	private ComboBox<String> jcb_fornitore;
	@FXML
	private TextField jtf_prodotto;
	@FXML
	private TextField jtf_ddt_num;
	@FXML
	private TableView<ArriviTRow> jt_view;
	@FXML
	private TableColumn<ArriviTRow, String> colCodice;
	@FXML
	private TableColumn<ArriviTRow, String> colNome;
	@FXML
	private TableColumn<ArriviTRow, String> colFornitore;
	@FXML
	private TableColumn<ArriviTRow, String> colNumBollaArrivo;
	@FXML
	private TableColumn<ArriviTRow, String> colDataBollaArrivo;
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
		if (UserSing.getInstance(false, "").getUtenteLoggato().getIdGruppo() != 8 && UserSing.getInstance(false, "").getUtenteLoggato().getIdGruppo() != 4)
			jt_view.setOnMouseClicked(null);
		
		initCBoxFornitore();
		setTableArrivi();
		
		ArrayList<ArriviTRow> al_data = ArriviQ.getListaOrdini(jtf_prodotto.getText().trim().toUpperCase(),
				jcb_fornitore.getSelectionModel().getSelectedItem(), jdc_inizio.getValue(), jdc_fine.getValue(),
				jtf_ddt_num.getText(), jdc_ddt_inizio.getValue(), jdc_ddt_fine.getValue());
		
		if (al_data != null)
		{
			ObservableList<ArriviTRow> data = FXCollections.observableArrayList(al_data);
			
			jt_view.setItems(data);
		}
	}
	
	private void initCBoxFornitore()
	{
		jcb_fornitore.getItems().clear();
		jcb_fornitore.getItems().add("");
		
		ArrayList<String> al_fornitori = new ArrayList<>();
		
		for (Fornitore fornitore : FornitoreSing.getInstance(false).getListaFornitori())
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
		colNumBollaArrivo.setCellValueFactory(new PropertyValueFactory<>("numBollaArrivo"));
		colDataBollaArrivo.setCellValueFactory(new PropertyValueFactory<>("dataBollaArrivo"));
		colNumLotti.setCellValueFactory(new PropertyValueFactory<>("numLotti"));
		colPesoLotto.setCellValueFactory(new PropertyValueFactory<>("pesoLotto"));
		colTotQta.setCellValueFactory(new PropertyValueFactory<>("totQta"));
		colLotto.setCellValueFactory(new PropertyValueFactory<>("lotto"));
		colDataArrivo.setCellValueFactory(new PropertyValueFactory<>("dataArrivo"));
		colNumOrdine.setCellValueFactory(new PropertyValueFactory<>("numOrdine"));
	}
	
	@FXML
	private void cercaBtnClick(MouseEvent event)
	{
		JFrame loadingWindow = new LoadingWindow().getInitWindow();
		Platform.runLater(() ->
		{
			ArrayList<ArriviTRow> al_data = ArriviQ.getListaOrdini(jtf_prodotto.getText().trim().toUpperCase(),
					jcb_fornitore.getSelectionModel().getSelectedItem(), jdc_inizio.getValue(), jdc_fine.getValue(),
					jtf_ddt_num.getText(), jdc_ddt_inizio.getValue(), jdc_ddt_fine.getValue());
			
			if (al_data != null)
			{
				ObservableList<ArriviTRow> data = FXCollections.observableArrayList(al_data);
				
				jt_view.setItems(data);
			}
			
			loadingWindow.dispose();
		});
	}
	
	@FXML
	private void jtViewMouseClick(MouseEvent event)
	{
		if (event.getClickCount() != 2)
			return;
		
		ArriviTRow sel_row = jt_view.getSelectionModel().getSelectedItem();
		
		if (sel_row == null)
			return;
		
		String lotto_new = DialogCreator.showInputDialog("Cambio lotto",
				"Inserisci il nuovo lotto del prodotto selezionato", "");
		
		if (lotto_new == null || lotto_new.trim().isEmpty())
			return;
		
		Boolean b_res = DialogCreator.showConfirmDialog("Conferma cambio lotto",
				"Sei sicuro di voler modificare il lotto del prodotto selezionato?", "",
				"Si", "No");
		
		if (b_res == null || !b_res)
			return;
		
		String cod_prod = sel_row.getCodice();
		String old_lotto = sel_row.getLotto();
		String cod_for = FornitoreSing.getInstance(false).getFornitoreByNome(sel_row.getFornitore()).getCodice();
		boolean b_update = ArriviQ.updateLotto(cod_prod, cod_for, sel_row.getIdArrivo(), old_lotto, lotto_new);
		
		if (!b_update)
		{
			DialogCreator.showAlertDialog("Errore",
					"Errore durante l'aggiornamento del lotto del prodotto selezionato",
					"", Alert.AlertType.ERROR);
			
			return;
		}
		
		DialogCreator.showAlertDialog("",
				"Aggiornamento lotto avvenuto con successo",
				"", Alert.AlertType.INFORMATION);
		
		cercaBtnClick(null);
	}
}