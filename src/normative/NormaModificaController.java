package normative;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;
import jfx_table_row.NormativaProdottoTRow;
import metodiFX.utils.DialogCreator;
import my.beans.MSSQL_TableData;
import my.metodi.ConnessionePG;
import my.metodi.SwitchDB;
import my.singleton.SingSapMSSQL;
import network.NetLogger;
import network.beans.LogType;
import normative.beans.ProdottiReqDati;

import javax.swing.*;
import java.net.URL;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Hashtable;
import java.util.ResourceBundle;
import java.util.Vector;

public class NormaModificaController implements Initializable
{
	private final String dbTifas = SwitchDB.getIstance().getDbTifas();
	private final ArrayList<ProdottiReqDati> al_pr_req = new ArrayList<>();
	private String codice_prodotto = "";
	private String codice_fornitore = "";

	private final static SingSapMSSQL singSap = SingSapMSSQL.getInstance();


	@FXML
	private TextField jtf_normativa;

	@FXML
	private TextField jtf_versione;

	@FXML
	private DatePicker jdc_anno;

	@FXML
	private CheckBox j_esito;

	@FXML
	private TextField jtf_commenti;

	@FXML
	private ComboBox<String> jcb_codiceSAP;

	@Override
	public void initialize(URL url, ResourceBundle rb) { }

	private ShowNormativaProdottoController parent;
	private NormativaProdottoTRow toEdit;

	public void initView(String codice_prodotto, String codice_fornitore, NormativaProdottoTRow normativa, ShowNormativaProdottoController parent)
	{

		this.parent = parent;
		this.toEdit = normativa;
		this.codice_prodotto = codice_prodotto;
		this.codice_fornitore = codice_fornitore;

		jtf_normativa.setText("");
		jtf_versione.setText("");
 		jdc_anno.setValue(LocalDate.now());
 		jtf_commenti.setText("");
 		j_esito.setSelected(true);




		//jcb_codiceSAP.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);
		ArrayList<MSSQL_TableData> listaNormative = this.singSap.getListaCertificazioni();
		jcb_codiceSAP.getItems().clear();
		listaNormative.stream().forEach( l -> jcb_codiceSAP.getItems().add(l.getName()));


		jcb_codiceSAP.getSelectionModel().selectedItemProperty().addListener((options, oldValue, newValue) -> {
			this.jtf_normativa.setText(newValue);
			String[] split = newValue.split("\\s+");
			if (split.length > 1){
				this.jtf_versione.setText(split[1]);
			}else {
				this.jtf_versione.setText("");
			}

		});



		if (normativa != null){
			jcb_codiceSAP.getSelectionModel().select(normativa.getSap_codice());
			jtf_normativa.setText(normativa.getNormativa());
			jtf_versione.setText(normativa.getVersione());
			jdc_anno.setValue(LocalDate.parse( normativa.getAnno()));


			jcb_codiceSAP.setVisible(false);
			jcb_codiceSAP.setEditable(false);
			jtf_normativa.setEditable(false);
			jtf_versione.setEditable(false);
			jdc_anno.setEditable(false);

			jtf_commenti.setText(normativa.getCommenti());
			j_esito.setSelected(normativa.getCheck());
		}
	}


	@FXML
	private void confermaBtnClick(MouseEvent event)
	{

		String codiceSap = jcb_codiceSAP.getSelectionModel().getSelectedItem();
		LocalDate ddt_data = jdc_anno.getValue();


		try
		{


			if (toEdit == null){
				String sql= "INSERT INTO public.prodotti2controllo_icea(esito_boolean, normativa, data, codice_prodotto, codice_fornitore, commenti, versione,  sap_codice) ";
				sql +=" VALUES (" +
						j_esito.isSelected() + "," +
						"'" + jtf_normativa.getText() +"', " +
						"'" + ddt_data +"', " +
						"'" + this.codice_prodotto +"', " +
						"'" +  this.codice_fornitore +"', " +
						"'" + jtf_commenti.getText() +"', " +
						"'" + jtf_versione.getText() +"', " +
						"'" + codiceSap +"' " +
						")";


				ConnessionePG con = new ConnessionePG(dbTifas);

				con.update(sql);
				con.close();
			}else {
				String sql= "update public.prodotti2controllo_icea SET esito_boolean = " + j_esito.isSelected() + ", commenti = '"+ jtf_commenti.getText() +"'  where "
				+ "codice_prodotto = '"+  this.codice_prodotto + "' AND codice_fornitore = '" + this.codice_fornitore + "' and normativa='" + jtf_normativa.getText() +"'";

				ConnessionePG con = new ConnessionePG(dbTifas);

				con.update(sql);
				con.close();
			}


			this.parent.aggiornaDatiTabella();

		}
		catch (SQLException e)
		{
			e.printStackTrace();


		}

		Stage stage = (Stage) jtf_normativa.getScene().getWindow();
		stage.close();


	}

	@FXML
	private void annullaBtnClick(MouseEvent event)
	{

		Stage stage = (Stage) jtf_normativa.getScene().getWindow();
		stage.close();

	}

}