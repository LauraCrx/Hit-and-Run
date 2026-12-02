package com.rootchecklab.emudetectors;

import android.content.Context;
import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

/** Diagnostics for displaying original private checks without changing their implementation. */
public final class EmuDetectorDiagnostics {
    public static final class Item {
        public final String name, status, detail;
        Item(String n, String s, String d) { name=n; status=s; detail=d; }
    }
    private EmuDetectorDiagnostics() {}

    public static List<Item> collect(Context context) {
        List<Item> out = new ArrayList<>();
        EmuDetector d = EmuDetector.with(context);
        addBoolean(out,d,"checkBasic()","checkBasic");
        addBoolean(out,d,"checkTelephony()","checkTelephony");
        addBoolean(out,d,"checkQEmuDrivers()","checkQEmuDrivers");
        addBoolean(out,d,"checkIp()","checkIp");
        addBoolean(out,d,"checkQEmuProps() [regra original]","checkQEmuProps");
        addBoolean(out,d,"checkPackageName()","checkPackageName");
        addFiles(out,d,"GENY_FILES","GENY");
        addFiles(out,d,"ANDY_FILES","ANDY");
        addFiles(out,d,"NOX_FILES","NOX");
        addFiles(out,d,"BLUE_FILES","BLUE");
        addFiles(out,d,"PIPES","PIPES");
        addFiles(out,d,"X86_FILES","X86");
        try {
            boolean b=EmuInputDevicesDetector.detect();
            out.add(bool("EmuInputDevicesDetector.detect()",b,"Leitura de /proc/bus/input/devices"));
        } catch(Throwable e) { out.add(err("EmuInputDevicesDetector.detect()",e)); }
        addProperties(out,context,d);
        try { out.add(bool("EmuDetector.detect() [resultado coletivo original]",d.detect(),
            "Resultado final original; os resultados individuais aparecem acima")); }
        catch(Throwable e) { out.add(err("EmuDetector.detect() [resultado coletivo original]",e)); }
        return out;
    }

    private static void addBoolean(List<Item> out,Object d,String label,String methodName) {
        try {
            Method m=d.getClass().getDeclaredMethod(methodName); m.setAccessible(true);
            out.add(bool(label,(Boolean)m.invoke(d),"Método privado original executado individualmente"));
        } catch(Throwable e) { out.add(err(label,e)); }
    }

    @SuppressWarnings({"rawtypes","unchecked"})
    private static void addFiles(List<Item> out,Object d,String fieldName,String enumName) {
        String label="checkFiles("+fieldName+")";
        try {
            Class<?> c=d.getClass();
            Field f=c.getDeclaredField(fieldName); f.setAccessible(true);
            String[] paths=(String[])f.get(null);
            Class<?> ec=Class.forName(c.getName()+"$EmulatorTypes");
            Object ev=Enum.valueOf((Class<? extends Enum>)ec.asSubclass(Enum.class),enumName);
            Method m=c.getDeclaredMethod("checkFiles",String[].class,ec); m.setAccessible(true);
            boolean result=(Boolean)m.invoke(d,paths,ev);
            StringBuilder sb=new StringBuilder("Caminhos: ");
            for(int i=0;i<paths.length;i++){if(i>0)sb.append(", ");sb.append(paths[i]);}
            out.add(bool(label,result,sb.toString()));
        } catch(Throwable e) { out.add(err(label,e)); }
    }

    private static void addProperties(List<Item> out,Context context,Object d) {
        try {
            Field pf=d.getClass().getDeclaredField("PROPERTIES"); pf.setAccessible(true);
            Object array=pf.get(null);
            Method gp=d.getClass().getDeclaredMethod("getProp",Context.class,String.class); gp.setAccessible(true);
            for(int i=0;i<Array.getLength(array);i++) {
                Object p=Array.get(array,i);
                Field nf=p.getClass().getDeclaredField("name");
                Field sf=p.getClass().getDeclaredField("seek_value");
                nf.setAccessible(true); sf.setAccessible(true);
                String name=(String)nf.get(p), expected=(String)sf.get(p);
                String actual=(String)gp.invoke(d,context,name);
                boolean match=expected==null ? actual!=null&&!actual.isEmpty()
                    : actual!=null&&actual.contains(expected);
                String value=actual==null?"<não foi possível ler>"
                    :(actual.isEmpty()?"<vazia / não definida>":"\""+actual+"\"");
                String criterion=expected==null?"propriedade presente":"conter \""+expected+"\"";
                out.add(new Item("Propriedade: "+name,
                    match?"SUSPEITA":(actual==null?"INDISPONÍVEL":"NÃO CORRESPONDE"),
                    "Valor: "+value+" | Critério: "+criterion));
            }
        } catch(Throwable e) { out.add(err("Leitura individual das propriedades Android",e)); }
    }
    private static Item bool(String n,boolean b,String d){return new Item(n,b?"DETECTADO":"NÃO DETECTADO",d);}
    private static Item err(String n,Throwable e){
        Throwable c=e; while(c.getCause()!=null)c=c.getCause();
        return new Item(n,"ERRO",c.getClass().getSimpleName()+(c.getMessage()==null?"":": "+c.getMessage()));
    }
}
