package jfx_table_row;

import javafx.scene.image.ImageView;

/**
 *
 * @author t.bernasconi
 */
public class ImageColumn 
{
    private ImageView image = null;
    
    public void setImage(ImageView img)
    {
	image = img;
    }
    
    public ImageView getImage()
    {
	return image;
    }
}