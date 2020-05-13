package jfx_table_row;

import javafx.beans.property.SimpleStringProperty;

public class StoricoApertureTRow
{
	private SimpleStringProperty lotto = new SimpleStringProperty("");
	private SimpleStringProperty kgAperti = new SimpleStringProperty("");
	private SimpleStringProperty dataApertura = new SimpleStringProperty("");
	private SimpleStringProperty dataFine = new SimpleStringProperty("");
	private SimpleStringProperty collocazione = new SimpleStringProperty("");
	
	public String getLotto()
	{
		return lotto.get();
	}
	
	public void setLotto(String lotto)
	{
		this.lotto.set(lotto);
	}
	
	public String getKgAperti()
	{
		return kgAperti.get();
	}
	
	public void setKgAperti(String kgAperti)
	{
		this.kgAperti.set(kgAperti);
	}
	
	public String getDataApertura()
	{
		return dataApertura.get();
	}
	
	public void setDataApertura(String dataApertura)
	{
		this.dataApertura.set(dataApertura);
	}
	
	public String getDataFine()
	{
		return dataFine.get();
	}
	
	public void setDataFine(String dataFine)
	{
		this.dataFine.set(dataFine);
	}
	
	public String getCollocazione()
	{
		return collocazione.get();
	}
	
	public void setCollocazione(String collocazione)
	{
		this.collocazione.set(collocazione);
	}
}
