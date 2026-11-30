package export_prodotti;

import export_prodotti.beans.EXP_ExportType;
import export_prodotti.generator.EXP_GiacExport;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.input.MouseEvent;
import metodiFX.utils.DialogCreator;
import metodiFX.utils.LoadingWindow;

import javax.swing.*;
import java.net.URL;
import java.util.Calendar;
import java.util.ResourceBundle;

public class EXP_GiacenzeFiscaleController implements Initializable
{	
	@FXML
	private ComboBox<String> jcb_anno;
	@FXML
	private CheckBox jchek_all_year;
	
	@Override
	public void initialize(URL location, ResourceBundle resources)
	{
		setAnni();
	}
	

	
	private void setAnni()
	{
		Calendar cal = Calendar.getInstance();
		int anno_fine = cal.get(Calendar.YEAR);
		
		jcb_anno.getItems().add("");
		
		for (int i = 2020; i <= anno_fine; i++)
			jcb_anno.getItems().add(Integer.toString(i));
	}
	

	
	@FXML
	private void creaExportBtnClick(MouseEvent event)
	{
		JFrame loadingWindow = new LoadingWindow().getInitWindow();
		Platform.runLater(() ->
		{
			
			int anno = Integer.parseInt(jcb_anno.getSelectionModel().getSelectedItem());
			Calendar c = Calendar.getInstance();
			String data_start = "";
			String data_end = "";
			
			if (anno == c.get(Calendar.YEAR))
			{
				loadingWindow.dispose();
				DialogCreator.showAlertDialog("Attenzione",
						"Non è possibile generare l'export l'anno corrente",
						"", Alert.AlertType.WARNING);
				return;
			}
			else
			{
				data_start = anno + "-01-01";
				data_end = (anno + 1) + "-01-01";
			}
			
			EXP_GiacExport exp_giacExport = new EXP_GiacExport(data_start, data_end, EXP_ExportType.GIACENZE_FISCALE, null);
			
			exp_giacExport.run();
			
			loadingWindow.dispose();
		});
	}
}