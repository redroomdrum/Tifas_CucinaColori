package jfx_table_row;

import javafx.beans.property.SimpleStringProperty;

public class ToDoOrdiniTRow
{
	private SimpleStringProperty codice = new SimpleStringProperty("");
	private SimpleStringProperty nome = new SimpleStringProperty("");
	private SimpleStringProperty giac = new SimpleStringProperty("");
	private SimpleStringProperty scortaMin = new SimpleStringProperty("");
	
	public String getCodice()
	{
		return codice.get();
	}
	
	public void setCodice(String codice)
	{
		this.codice.set(codice);
	}
	
	public String getNome()
	{
		return nome.get();
	}
	
	public void setNome(String nome)
	{
		this.nome.set(nome);
	}
	
	public String getGiac()
	{
		return giac.get();
	}
	
	public void setGiac(String giac)
	{
		this.giac.set(giac);
	}
	
	public String getScortaMin()
	{
		return scortaMin.get();
	}
	
	public void setScortaMin(String scortaMin)
	{
		this.scortaMin.set(scortaMin);
	}
}
