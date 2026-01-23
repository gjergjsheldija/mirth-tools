/**
 * MIRTH Hl7v2 Validation
 * <p>
 * Copyright (c) 2024, Gjergj Sheldija
 * All rights reserved.
 *
 * @author Gjergj Sheldija <gjergj@sheldija.net>
 * @copyright 2024, Gjergj Sheldija
 * @license All rights reserved.
 * @since 2024-08-22
 */


package com.gjergjsheldija.hl7v2validation.type;

import java.util.HashMap;
import java.util.Map;

public enum Encoding {
    ER7("er7"),
    XML("xml");

    private static Map<String, Encoding> CODE_TO_ENUM = new HashMap<>();


    static {
        for (Encoding next : Encoding.values()) {
            CODE_TO_ENUM.put(next.getCode(), next);
        }
    }

    private final String myCode;

    /**
     * Constructor
     */
    Encoding(String theCode) {
        myCode = theCode;
    }

    /**
     * Gets the value from an incoming string
     *
     * @param theCode
     * @return enum value
     */
    public static Encoding fromString(String theCode) {
        for (Encoding o : Encoding.values()) {
            if (o.myCode.equalsIgnoreCase(theCode)) {
                return o;
            }
        }
        return null;
    }

    /**
     * Returns the enumerated value associated with this code
     */
    public Encoding forCode(String theCode) {
        Encoding retVal = CODE_TO_ENUM.get(theCode);
        return retVal;
    }

    /**
     * Returns the code associated with this enumerated value
     */
    public String getCode() {
        return myCode;
    }

}
