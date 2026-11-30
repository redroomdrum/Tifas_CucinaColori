package cucinacolorigestione.beans;

public class Prodotto
{
	private String codice = "";
	private String nome = "";
	private String fornitore = "";
	private boolean uso = true;
	private boolean attivoFornitore = true; //MG : modifica archivio_prodotti2fornitore
	private String data_fine_uso_manuale = null;
	private String data_fine_utilizzo = null;
	private String classe = "";
	private String classeSpec = null;
	private String tipo = "";
	private Integer silos = null;
	
	public String getCodice()
	{
		return codice;
	}
	
	public void setCodice(String codice)
	{
		this.codice = codice;
	}
	
	public String getNome()
	{
		return nome;
	}
	
	public void setNome(String nome)
	{
		this.nome = nome;
	}
	
	public String getFornitore()
	{
		return fornitore;
	}
	
	public void setFornitore(String fornitore)
	{
		this.fornitore = fornitore;
	}
	
	public boolean getUso()
	{
		return uso;
	}
	
	public void setUso(boolean uso)
	{
		this.uso = uso;
	}
	
	//MG : modifica archivio_prodotti2fornitore
	public boolean isAttivoFornitore()
	{
		return attivoFornitore;
	}
	
	//MG : modifica archivio_prodotti2fornitore
	public void setAttivoFornitore(boolean attivoFornitore)
	{
		this.attivoFornitore = attivoFornitore;
	}
	
	public String getDataFineUsoManuale()
	{
		return data_fine_uso_manuale;
	}
	
	public void setDataFineUsoManuale(String data_fine_uso_manuale)
	{
		this.data_fine_uso_manuale = data_fine_uso_manuale;
	}



	public String getClasse()
	{
		return classe;
	}
	
	public void setClasse(String classe)
	{
		this.classe = classe;
	}
	
	public String getClasseSpec()
	{
		return classeSpec;
	}
	
	public void setClasseSpec(String classeSpec)
	{
		this.classeSpec = classeSpec;
	}
	
	public String getTipo()
	{
		return tipo;
	}
	
	public void setTipo(String tipo)
	{
		this.tipo = tipo;
	}
	
	public Integer getSilos()
	{
		return silos;
	}
	
	public void setSilos(Integer silos)
	{
		this.silos = silos;
	}

	public void setDataFineUtilizzo(String data_fine_uso_manuale)
	{
		this.data_fine_utilizzo = data_fine_uso_manuale;
	}

	public String getDataFineUtilizzo()
	{
	  	return this.data_fine_utilizzo;
	}

}