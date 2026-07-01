package com.sample;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TblDicValue {

  private String id;
  private String value;
  private String text;
  private String orderNo;
  private String typeCode;

}
