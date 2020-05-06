package arrivi;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.EventHandler;
import javafx.scene.control.ComboBox;
import javafx.scene.input.KeyEvent;

/**
 * @author t.bernasconi
 */
public class AutoCompleteComboBoxListener<T> implements EventHandler<KeyEvent>
{
	private ComboBox comboBox;
	private StringBuilder sb;
	private ObservableList<T> data;
	private boolean moveCaretToPos = false;
	private int caretPos;
	
	public AutoCompleteComboBoxListener(final ComboBox comboBox)
	{
		this.comboBox = comboBox;
		this.sb = new StringBuilder();
		this.data = comboBox.getItems();
		this.comboBox.setEditable(true);
		this.comboBox.setOnKeyPressed((KeyEvent t) ->
		{
			comboBox.hide();
		});
		this.comboBox.setOnKeyReleased(AutoCompleteComboBoxListener.this);
	}
	
	@Override
	public void handle(KeyEvent event)
	{
		switch (event.getCode())
		{
			case UP:
				caretPos = -1;
				moveCaret(comboBox.getEditor().getText().length());
				
				return;
			case DOWN:
				if (!comboBox.isShowing())
					comboBox.show();
				
				caretPos = -1;
				moveCaret(comboBox.getEditor().getText().length());
				
				return;
			case BACK_SPACE:
			case DELETE:
				moveCaretToPos = true;
				caretPos = comboBox.getEditor().getCaretPosition();
				break;
			case RIGHT:
			case LEFT:
			case HOME:
			case END:
			case TAB:
				return;
			default:
				break;
		}
		
		ObservableList<T> list = FXCollections.observableArrayList();
		
		for (int i = 0; i < data.size(); i++)
			if (data.get(i).toString().toLowerCase().contains(AutoCompleteComboBoxListener.this.comboBox.getEditor().getText().toLowerCase()))
				list.add(data.get(i));
		
		String t = comboBox.getEditor().getText();
		
		comboBox.setItems(list);
		comboBox.getEditor().setText(t);
		
		if (!moveCaretToPos)
			caretPos = -1;
		
		moveCaret(t.length());
		
		if (!list.isEmpty())
			comboBox.show();
	}
	
	private void moveCaret(int textLength)
	{
		if (caretPos == -1)
			comboBox.getEditor().positionCaret(textLength);
		else
			comboBox.getEditor().positionCaret(caretPos);
		
		moveCaretToPos = false;
	}
}