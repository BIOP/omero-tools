package ch.epfl.biop;

import ij.IJ;

import javax.swing.*;

public class IJLogger {
    public static void info(String title, String message){ IJ.log(Utils.getCurrentDateAndHour() + "   [INFO]             ["+title+"] -- "+message);  }
    public static void warn(String title, String message){ IJ.log(Utils.getCurrentDateAndHour() + "   [WARNING]    ["+title+"] -- "+message);  }
    public static void error(String title, String message){ IJ.log(Utils.getCurrentDateAndHour() + "   [ERROR]        ["+title+"] -- "+message); }
    public static void error(String title, String message, Exception e){
        error(title, message);
        error(e.toString(), "\n"+Utils.getErrorStackTraceAsString(e));
    }
    public static void info(String message){ IJ.log(Utils.getCurrentDateAndHour() + "   [INFO]             "+message); }
    public static void warn(String message){ IJ.log(Utils.getCurrentDateAndHour() + "   [WARNING]    "+message);}
    public static void error(String message){ IJ.log(Utils.getCurrentDateAndHour() + "   [ERROR]        "+message);  }
    public static void error(String message, Exception e){
        error(message);
        error(e.toString(), "\n"+Utils.getErrorStackTraceAsString(e));
    }

    public static void showErrorMessage(String title, String content){
        showMessage(title, content, JOptionPane.ERROR_MESSAGE);
    }

    public static void showMessage(String title, String content, int type){
        if(title == null)
            title = "";
        if(content == null)
            content = "";

        JOptionPane.showMessageDialog(new JFrame(), content, title, type);
    }
}
