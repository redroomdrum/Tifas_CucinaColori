package jfx_table_row;

import javafx.beans.property.SimpleStringProperty;

public class StoricoPrezziTRow
{
	private SimpleStringProperty data = new SimpleStringProperty("");
	private SimpleStringProperty prezzo = new SimpleStringProperty("");
	
	public String getData()
	{
		return data.get();
	}
	
	public SimpleStringProperty dataProperty()
	{
		return data;
	}
	
	public void setData(String data)
	{
		this.data.set(data);
	}
	
	public String getPrezzo()
	{
		return prezzo.get();
	}
	
	public SimpleStringProperty prezzoProperty()
	{
		return prezzo;
	}
	
	public void setPrezzo(String prezzo)
	{
		this.prezzo.set(prezzo);
	}
}