package utils;

import javafx.scene.control.*;
import javafx.scene.layout.GridPane;

import java.util.TreeMap;

public class CustomDialogCreator
{
	public static TreeMap<String, String> showNewFraseDialog(String title, String header, String start_frase)
	{
		Dialog<TreeMap<String, String>> dialog = new Dialog<>();
		
		dialog.setTitle(title);
		dialog.setHeaderText(header);
		
		ButtonType confirmButtonType = new ButtonType("Inserisci", ButtonBar.ButtonData.OK_DONE);
		
		dialog.getDialogPane().getButtonTypes().addAll(confirmButtonType, ButtonType.CANCEL);
		
		Label lbl_frase = new Label("Codice frase:\t");
		Label lbl_nota = new Label("Descrizione:\t");
		TextField jtf_cod = new TextField();
		TextField jtf_descr = new TextField();
		GridPane gridPane = new GridPane();
		
		jtf_cod.setText(start_frase);
		
		jtf_cod.setPrefWidth(400);
		jtf_descr.setPrefWidth(400);
		
		gridPane.setVgap(10);
		
		gridPane.add(lbl_frase, 0,0);
		gridPane.add(jtf_cod, 1,0);
		
		gridPane.add(lbl_nota, 0,1);
		gridPane.add(jtf_descr, 1,1);
		
		dialog.getDialogPane().setContent(gridPane);
		dialog.showAndWait();
		
		TreeMap<String, String> tm_out = new TreeMap<>();
		
		tm_out.put("codice", jtf_cod.getText().trim());
		tm_out.put("nota", jtf_descr.getText().trim());
		
		return tm_out;
	}
}