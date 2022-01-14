package silos.beans;

import java.time.LocalDateTime;

public class SILOS_ProdData
{
	private String codice = "";
	private String nome = "";
	private String codiceFornitore = "";
	private String nomeFornitore = "";
	private int idSilos = -1;
	private LocalDateTime dataEliminazioneManuale = null;
	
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
	
	public String getCodiceFornitore()
	{
		return codiceFornitore;
	}
	
	public void setCodiceFornitore(String codiceFornitore)
	{
		this.codiceFornitore = codiceFornitore;
	}
	
	public String getNomeFornitore()
	{
		return nomeFornitore;
	}
	
	public void setNomeFornitore(String nomeFornitore)
	{
		this.nomeFornitore = nomeFornitore;
	}
	
	public int getIdSilos()
	{
		return idSilos;
	}
	
	public void setIdSilos(int idSilos)
	{
		this.idSilos = idSilos;
	}
	
	public LocalDateTime getDataEliminazioneManuale()
	{
		return dataEliminazioneManuale;
	}
	
	public void setDataEliminazioneManuale(LocalDateTime dataEliminazioneManuale)
	{
		this.dataEliminazioneManuale = dataEliminazioneManuale;
	}
}