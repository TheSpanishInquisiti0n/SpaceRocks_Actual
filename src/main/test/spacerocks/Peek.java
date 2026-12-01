package spacerocks;

import java.lang.reflect.Field;

public class Peek{
    public static Object get(Object target,String name){
        Class<?> type=target.getClass();
        while(type!=null){
            try{
                Field field=type.getDeclaredField(name);
                field.setAccessible(true);
                return field.get(target);
            }
            catch(NoSuchFieldException e){
                type=type.getSuperclass();
            }
            catch(IllegalAccessException e){
                throw new RuntimeException(e);
            }
        }
        throw new RuntimeException("no field "+name);
    }

    public static int getInt(Object target,String name){
        return (Integer)get(target,name);
    }

    public static boolean getBoolean(Object target,String name){
        return (Boolean)get(target,name);
    }
}
