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

public class EXP_GiacenzeController implements Initializable
{
	private final DialogCreator dialogCreator = DialogCreator.getInstance();
	
	@FXML
	private ComboBox<String> jcb_anno;
	@FXML
	private ComboBox<String> jcb_mese;
	@FXML
	private CheckBox jchek_all_year;
	@FXML
	private Button jb_crea_export;
	
	@Override
	public void initialize(URL location, ResourceBundle resources)
	{
		initCBox();
		setAnni();
	}
	
	private void initCBox()
	{
		jcb_mese.getItems().clear();
		jcb_mese.getItems().add("");
		
		for (int i = 1; i <= 12; i++)
			jcb_mese.getItems().add(Integer.toString(i));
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
	private void jCheckAllYearClick(MouseEvent event)
	{
		if (jchek_all_year.isSelected())
		{
			jcb_mese.getSelectionModel().select("");
			jcb_mese.setDisable(true);
		}
		else
			jcb_mese.setDisable(false);
	}
	
	@FXML
	private void creaExportBtnClick(MouseEvent event)
	{
		JFrame loadingWindow = new LoadingWindow().getInitWindow();
		Platform.runLater(() ->
		{
			boolean all_year = jchek_all_year.isSelected();
			int anno = Integer.parseInt(jcb_anno.getSelectionModel().getSelectedItem());
			Calendar c = Calendar.getInstance();
			String data_start = "";
			String data_end = "";
			
			if (!all_year)
			{
				int mese = Integer.parseInt(jcb_mese.getSelectionModel().getSelectedItem());
				
				if (anno == c.get(Calendar.YEAR) && mese == (c.get(Calendar.MONTH) + 1))
				{
					loadingWindow.dispose();
					dialogCreator.showAlertDialog("Attenzione",
							"Non è possibile generare l'export dei consumi per il mese corrente",
							"", Alert.AlertType.WARNING);
					
					return;
				}
				
				String s_mese_start = "";
				String s_mese_end = "";
				
				if (mese>= 10)
					s_mese_start = Integer.toString(mese);
				else
					s_mese_start = "0" + mese;
				
				if (mese + 1 >= 10)
					s_mese_end = Integer.toString(mese + 1);
				else
					s_mese_end = "0" + (mese + 1);
				
				data_start = anno + "-" + s_mese_start + "-01";
				data_end = anno + "-" + s_mese_end + "-01";
			}
			else
			{
				data_start = anno + "-01-01";
				data_end = (anno + 1) + "-01-01";
			}
			
			EXP_GiacExport exp_giacExport = new EXP_GiacExport(data_start, data_end, EXP_ExportType.GIACENZE, null);
			
			exp_giacExport.run();
			
			loadingWindow.dispose();
		});
	}
}