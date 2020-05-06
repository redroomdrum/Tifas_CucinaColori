package jfx_table_row;

import javafx.beans.property.SimpleStringProperty;

public class FornitoreTRow
{
	private SimpleStringProperty codice = new SimpleStringProperty("");
	private SimpleStringProperty nome = new SimpleStringProperty("");
	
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
}
