package com.yml.lotterysystem.dao.dataobject;

import lombok.Data;

/**
 * User: YY_ang
 */
@Data
public class Encrypt {

    private  String value;
    public  Encrypt(){

    }
    public  Encrypt(String value){
        this.value=value;
    }
}
