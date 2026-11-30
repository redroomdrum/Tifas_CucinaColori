package utils;

import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.util.Pair;

import java.util.Date;
import java.time.LocalDate;
import java.util.Optional;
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


	public static LocalDate showDatePicker(String title, String header)
	{
		Dialog<ButtonType> dialog = new Dialog<>();

		dialog.setTitle(title);
		dialog.setHeaderText(header);

		ButtonType confirmButtonType = new ButtonType("OK", ButtonBar.ButtonData.OK_DONE);

		dialog.getDialogPane().getButtonTypes().addAll(confirmButtonType, ButtonType.CANCEL);


		DatePicker datePicker = new DatePicker();
		datePicker.setOnAction(e -> {
			LocalDate date = datePicker.getValue();
			System.err.println("Selected date: " + date);
		});

		GridPane gridPane = new GridPane();
		gridPane.setVgap(10);
		gridPane.add(datePicker, 0,0);

		dialog.getDialogPane().setContent(gridPane);

		Optional<ButtonType> result = dialog.showAndWait();
		if (result.isPresent() && result.get().getButtonData() == ButtonType.OK.getButtonData()) {
			LocalDate date = datePicker.getValue();
			return date;
		}

		return null;
	}

	public static Pair<LocalDate,LocalDate> showIntervalDatePicker(String title, String header)
	{
		Dialog<ButtonType> dialog = new Dialog<>();

		dialog.setTitle(title);
		dialog.setHeaderText(header);

		ButtonType confirmButtonType = new ButtonType("OK", ButtonBar.ButtonData.OK_DONE);

		dialog.getDialogPane().getButtonTypes().addAll(confirmButtonType, ButtonType.CANCEL);


		DatePicker datePickerFrom = new DatePicker();
		DatePicker datePickerTo = new DatePicker();



		GridPane gridPane = new GridPane();
		gridPane.setVgap(10);
		gridPane.add(datePickerFrom, 0,0);
		gridPane.add(datePickerTo, 1,0);

		dialog.getDialogPane().setContent(gridPane);

		Optional<ButtonType> result = dialog.showAndWait();
		if (result.isPresent() && result.get().getButtonData() == ButtonType.OK.getButtonData()) {
			LocalDate from = datePickerFrom.getValue();
			LocalDate to = datePickerTo.getValue();
			return new Pair<LocalDate, LocalDate>(from, to);

		}

		return null;
	}
}