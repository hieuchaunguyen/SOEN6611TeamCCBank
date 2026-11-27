import com.sun.source.tree.*;
import com.sun.source.util.*;
import javax.tools.*;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.io.*;

/** P8: AST-based WMC, CF and Henderson-Sellers LCOM* for project classes. */
public class OOMetricsAnalyzer {
    static class Cls {
        String name, simple, file;
        Set<String> fields = new LinkedHashSet<>();
        List<MethodTree> methods = new ArrayList<>();
        Set<String> deps = new TreeSet<>();
        Set<String> inheritance = new HashSet<>();
        int wmc, methodCount, sumAccess;
        double lcom = Double.NaN;
    }
    static Map<String,Cls> classes = new TreeMap<>();
    static List<CompilationUnitTree> units = new ArrayList<>();
    static Map<String,Integer> weights = new HashMap<>();
    static String clean(String s) { return s.replaceAll("<[^>]*>", "").replace("[]", "").trim(); }
    static String csv(String s) { return "\""+s.replace("\"", "\"\"")+"\""; }
    static String simple(String s) { String[] p=clean(s).split("\\."); return p[p.length-1]; }
    static String resolve(String token, String self) {
        String t=simple(token);
        if(t.equals(self)) return null;
        String found=null;
        for(Cls c:classes.values()) if(c.simple.equals(t)) {
            if(found!=null) return null; // ambiguous simple class name
            found=c.name;
        }
        return found;
    }
    static String signature(MethodTree m) {
        StringBuilder b=new StringBuilder(m.getName().toString()).append('(');
        for(int i=0;i<m.getParameters().size();i++) {
            if(i>0)b.append(',');
            b.append(m.getParameters().get(i).getType());
        }
        return b.append(')').toString();
    }
    static void write(Path p,List<String> lines)throws IOException {
        if(p.getParent()!=null) Files.createDirectories(p.getParent());
        Files.write(p,lines,StandardCharsets.UTF_8);
    }
    public static void main(String[] args)throws Exception {
        if(args.length!=3){System.err.println("Usage: java OOMetricsAnalyzer <source-dir> <p7-csv> <output-dir>");return;}
        Path root=Paths.get(args[0]), input=Paths.get(args[1]), out=Paths.get(args[2]);
        if(!Files.isDirectory(root)||!Files.isRegularFile(input))throw new IOException("Missing source folder or P7 CSV");
        // Reuse measured, non-normalized cyclomatic complexity weights from P7.
        List<String> lines=Files.readAllLines(input,StandardCharsets.UTF_8);
        for(String line:lines.subList(1,lines.size())) {
            // P7 CSV has quoted File,Class,Method,Decisions,CyclomaticComplexity.
            List<String> cells=new ArrayList<>();
            java.util.regex.Matcher matcher=java.util.regex.Pattern.compile("\"((?:\"\"|[^\"])*)\"|([^,]+)").matcher(line);
            while(matcher.find())cells.add(matcher.group(1)!=null?matcher.group(1).replace("\"\"","\""):matcher.group(2).trim());
            if(cells.size()>=5)weights.merge(cells.get(1),Integer.parseInt(cells.get(4)),Integer::sum);
        }
        List<File> files=new ArrayList<>();
        try(java.util.stream.Stream<Path> stream=Files.walk(root)){
            stream.filter(p->p.toString().endsWith(".java")).sorted().forEach(p->files.add(p.toFile()));
        }
        JavaCompiler compiler=ToolProvider.getSystemJavaCompiler();
        if(compiler==null)throw new IllegalStateException("Run using JDK, not JRE");
        try(StandardJavaFileManager fm=compiler.getStandardFileManager(null,null,null)) {
            JavacTask task=(JavacTask)compiler.getTask(null,fm,null,Arrays.asList("-proc:none"),null,fm.getJavaFileObjectsFromFiles(files));
            for(CompilationUnitTree u:task.parse())units.add(u);
        }
        // Pass 1: discover all top-level and nested classes and their own fields/methods.
        for(CompilationUnitTree u:units){
            String pkg=u.getPackageName()==null?"":u.getPackageName().toString();
            new TreePathScanner<Void,String>() {
                @Override public Void visitClass(ClassTree t,String parent){
                    String name=(parent==null?(pkg.isEmpty()?"":pkg+"."):parent+".")+t.getSimpleName();
                    if(t.getSimpleName().length()==0)return null;
                    Cls c=new Cls(); c.name=name;c.simple=t.getSimpleName().toString();
                    c.file=Paths.get(u.getSourceFile().toUri()).getFileName().toString();
                    classes.put(name,c);
                    for(Tree member:t.getMembers()) {
                        if(member instanceof VariableTree)vAdd(c,(VariableTree)member);
                        else if(member instanceof MethodTree)c.methods.add((MethodTree)member);
                    }
                    return super.visitClass(t,name);
                }
            }.scan(u,null);
        }
        // Pass 2: measure field accesses and class references, including member types.
        List<String> detail=new ArrayList<>();
        detail.add("Class,Method,AccessedFields,FieldCount");
        for(CompilationUnitTree u:units){
            String pkg=u.getPackageName()==null?"":u.getPackageName().toString();
            new TreePathScanner<Void,String>(){
                @Override public Void visitClass(ClassTree t,String parent){
                    if(t.getSimpleName().length()==0)return null;
                    String name=(parent==null?(pkg.isEmpty()?"":pkg+"."):parent+".")+t.getSimpleName();
                    Cls c=classes.get(name);
                    if(c==null)return null;
                    if(t.getExtendsClause()!=null) addInheritance(c,t.getExtendsClause().toString());
                    for(Tree impl:t.getImplementsClause())addInheritance(c,impl.toString());
                    // Scan only this class's members, not nested class declarations.
                    // A qualified nested type is ONE dependency, not two.
                    TreeScanner<Void,Void> dependencyScanner = new TreeScanner<Void,Void>() {
                        @Override public Void visitClass(ClassTree x,Void z) { return null; }
                        @Override public Void visitIdentifier(IdentifierTree x,Void z) {
                            addDep(c,x.getName().toString());
                            return null;
                        }
                        @Override public Void visitMemberSelect(MemberSelectTree x,Void z) {
                            String qualified = x.toString();
                            String nested = null;
                            for (Cls candidate : classes.values()) {
                                if (candidate.name.equals(qualified) ||
                                        candidate.name.endsWith("." + qualified)) {
                                    if (nested != null && !nested.equals(candidate.name)) {
                                        nested = null; break;
                                    }
                                    nested = candidate.name;
                                }
                            }
                            if (nested != null && nested.contains(".CustomExceptions.")) {
                                if (!nested.equals(c.name)) c.deps.add(nested);
                                return null; // do not count CustomExceptions separately
                            }
                            addDep(c,x.getIdentifier().toString());
                            return super.visitMemberSelect(x,z);
                        }
                    };
                    for (Tree member : t.getMembers()) {
                        if (!(member instanceof ClassTree)) dependencyScanner.scan(member, null);
                    }
                    for(MethodTree m:c.methods) {
                        if(m.getBody()==null)continue;
                        Set<String> touched=new TreeSet<>();
                        // Direct access only; do not count a call to another method as field access.
                        new TreeScanner<Void,Void>(){
                            @Override public Void visitClass(ClassTree x,Void z){return null;}
                            @Override public Void visitIdentifier(IdentifierTree x,Void z){
                                if(c.fields.contains(x.getName().toString()))touched.add(x.getName().toString());
                                return super.visitIdentifier(x,z);
                            }
                            @Override public Void visitMemberSelect(MemberSelectTree x,Void z){
                                String expr=x.getExpression().toString();
                                if((expr.equals("this")||expr.equals(c.simple))&&c.fields.contains(x.getIdentifier().toString()))touched.add(x.getIdentifier().toString());
                                return super.visitMemberSelect(x,z);
                            }
                        }.scan(m.getBody(),null);
                        c.methodCount++;
                        c.sumAccess+=touched.size();
                        detail.add(csv(c.name)+","+csv(signature(m))+","+csv(String.join(";",touched))+","+touched.size());
                    }
                    return super.visitClass(t,name);
                }
                void addInheritance(Cls c,String type){String target=resolve(type,c.simple);if(target!=null)c.inheritance.add(target);}
                void addDep(Cls c,String token){String target=resolve(token,c.simple);if(target!=null)c.deps.add(target);}
            }.scan(u,null);
        }
        List<String> summary=new ArrayList<>(), edges=new ArrayList<>();
        summary.add("Class,File,MethodsWithBodies,Fields,FieldAccessPairs,WMC,LCOMStar,OutgoingNonInheritanceCouplings");
        edges.add("ClientClass,SupplierClass");
        int count=classes.size(), links=0, totalWmc=0;
        for(Cls c:classes.values()){
            c.wmc=weights.getOrDefault(c.name,0);
            totalWmc+=c.wmc;
            if(c.methodCount>1 && !c.fields.isEmpty()){
                // Henderson-Sellers: (m - (sum(mu(A))/a))/(m-1)
                c.lcom=(c.methodCount-(double)c.sumAccess/c.fields.size())/(c.methodCount-1);
            }
            // CF ignores inheritance; directed unique class-client -> supplier pairs.
            c.deps.removeAll(c.inheritance);
            links+=c.deps.size();
            for(String d:c.deps)edges.add(csv(c.name)+","+csv(d));
            summary.add(csv(c.name)+","+csv(c.file)+","+c.methodCount+","+c.fields.size()+","+c.sumAccess+","+c.wmc+","
                    +(Double.isNaN(c.lcom)?"NA":String.format(Locale.US,"%.4f",c.lcom))+","+c.deps.size());
        }
        write(out.resolve("oo_metrics.csv"),summary);
        write(out.resolve("method_field_access.csv"),detail);
        write(out.resolve("coupling_edges.csv"),edges);
        double cf=count>1?(double)links/(count*(count-1)):Double.NaN;
        System.out.println("Classes: "+count);
        System.out.println("WMC sum: "+totalWmc+" (P7 sum: "+weights.values().stream().mapToInt(Integer::intValue).sum()+")");
        System.out.println("CF directed links: "+links+" / "+count+"*("+count+"-1)");
        System.out.printf(Locale.US,"CF: %.4f%n",cf);
        System.out.println("Results saved: "+out.toAbsolutePath());
    }
    static void vAdd(Cls c,VariableTree v){c.fields.add(v.getName().toString());}
}
