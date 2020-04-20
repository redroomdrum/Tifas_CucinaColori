package frasi_rischio;

import java.util.Vector;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author t.bernasconi
 */
public class FR_TableModel extends DefaultTableModel
{
    public FR_TableModel()
    {
	super(new String[] {"Codice", "Nota", ""}, 0);
    }
    
    @Override
    public boolean isCellEditable(int row, int column)
    {
	return column == 2;
    }
    
    @Override
    public Class<?> getColumnClass(int columnIndex)
    {
	if (columnIndex == 2)
	    return Boolean.class;
	
	return String.class;
    }
    
    @Override
    public void setValueAt(Object aValue, int row, int column)
    {
	if (aValue instanceof Boolean && column == 2)
	{
	    Vector rowData = (Vector)getDataVector().get(row);
	    
	    rowData.set(2, (boolean)aValue);
	    fireTableCellUpdated(row, column);
	}
    }
}