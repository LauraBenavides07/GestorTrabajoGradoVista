package presentation.interfaces;

import edu.unicauca.presentation.LoginFrame;

/**
 * Contrato para los controladores del inicio de sesion
 * @see GUIRegister
 * 
 * @author javiersolanop777
 */
public interface iGUILoginController {
    
    /**
     * Metodo para la arrancar la vista
     */
    void run();
    
    /**
     * Metodo para la definicion de la accion de iniciar sesion
     * 
     * @param prmGUILogin Recibe la referencia de la vista
     */
    void login(LoginFrame prmGUILogin);
}
