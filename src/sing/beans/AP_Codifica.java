package sing.beans;

public class AP_Codifica
{
	private String tipo = "";
	private String classe = "";
	private String codiceLimite = null;
	private String codiceMinimo = null;
	private String classeSpec = "";
	
	public String getTipo()
	{
		return tipo;
	}
	
	public void setTipo(String tipo)
	{
		this.tipo = tipo;
	}
	
	public String getClasse()
	{
		return classe;
	}
	
	public void setClasse(String classe)
	{
		this.classe = classe;
	}
	
	public String getCodiceLimite()
	{
		return codiceLimite;
	}
	
	public void setCodiceLimite(String codiceLimite)
	{
		this.codiceLimite = codiceLimite;
	}
	
	public String getClasseSpec()
	{
		return classeSpec;
	}
	
	public void setClasseSpec(String classeSpec)
	{
		this.classeSpec = classeSpec;
	}
	
	public String getCodiceMinimo()
	{
		return codiceMinimo;
	}
	
	public void setCodiceMinimo(String codiceMinimo)
	{
		this.codiceMinimo = codiceMinimo;
	}
}