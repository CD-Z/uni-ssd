import java.io.File;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

/**
 * Loads a TU Wien course catalogue with DOM, computes aggregate information,
 * stores it in the tree and writes the result.
 *
 * Usage: java DomStats ex7.xml ex7-out.xml
 */
public final class DomStats {

    public static void main(String[] args) throws Exception {
        if (args.length != 2) {
            System.err.println("Usage: java DomStats <input.xml> <output.xml>");
            System.exit(2);
        }

        Document doc = DocumentBuilderFactory.newInstance()
                .newDocumentBuilder().parse(new File(args[0]));
        Element root = doc.getDocumentElement();

        // Course -> curricula that reference it.
        Map<String, Set<String>> usedIn = new LinkedHashMap<>();
        NodeList curricula = root.getElementsByTagName("curriculum");
        double totalCourseEcts = 0, totalWeeklyHours = 0;
        int courseCount = 0;
        Map<String, double[]> byKind = new LinkedHashMap<>();

        NodeList courses = root.getElementsByTagName("course");
        for (int i = 0; i < courses.getLength(); i++) {
            Element course = (Element) courses.item(i);
            double ects = number(text(course, "ects"));
            totalCourseEcts += ects;
            totalWeeklyHours += number(text(course, "weeklyHours"));
            courseCount++;
            double[] agg = byKind.computeIfAbsent(text(course, "kind"), k -> new double[2]);
            agg[0]++;
            agg[1] += ects;
        }

        for (int i = 0; i < curricula.getLength(); i++) {
            Element curriculum = (Element) curricula.item(i);
            String code = curriculum.getAttribute("studyCode");
            int modules = 0, refs = 0;
            double moduleEcts = 0;
            Set<String> distinct = new LinkedHashSet<>();
            for (Element module : elements(curriculum.getElementsByTagName("module"))) {
                modules++;
                moduleEcts += number(text(module, "ects"));
                for (Element ref : elements(module.getElementsByTagName("courseRef"))) {
                    refs++;
                    String number = ref.getAttribute("number");
                    distinct.add(number);
                    usedIn.computeIfAbsent(number, k -> new LinkedHashSet<>()).add(code);
                }
            }
            double totalEcts = number(text(curriculum, "totalEcts"));
            curriculum.setAttribute("modules", String.valueOf(modules));
            curriculum.setAttribute("moduleEcts", fmt(moduleEcts));
            curriculum.setAttribute("courseRefs", String.valueOf(refs));
            curriculum.setAttribute("distinctCourses", String.valueOf(distinct.size()));
            curriculum.setAttribute("moduleEctsShare",
                    fmt(totalEcts == 0 ? 0 : moduleEcts / totalEcts * 100) + "%");
        }

        for (Element course : elements(courses)) {
            String number = course.getAttribute("number");
            double assessmentWeight = 0;
            NodeList assessments = course.getElementsByTagName("assessment");
            for (Element a : elements(assessments)) {
                assessmentWeight += number(a.getAttribute("weight"));
            }
            course.setAttribute("lecturers",
                    String.valueOf(course.getElementsByTagName("lecturer").getLength()));
            course.setAttribute("assessments", String.valueOf(assessments.getLength()));
            course.setAttribute("assessmentWeightSum", fmt(assessmentWeight));
            course.setAttribute("curricula",
                    String.valueOf(usedIn.getOrDefault(number, Set.of()).size()));
        }

        Element stats = doc.createElement("statistics");
        stats.setAttribute("courses", String.valueOf(courseCount));
        stats.setAttribute("curricula", String.valueOf(curricula.getLength()));
        stats.setAttribute("weeklyHours", fmt(totalWeeklyHours));
        stats.setAttribute("ects", fmt(totalCourseEcts));
        stats.setAttribute("averageEctsPerCourse",
                fmt(courseCount == 0 ? 0 : totalCourseEcts / courseCount));
        for (var entry : byKind.entrySet()) {
            Element kind = doc.createElement("kind");
            kind.setAttribute("name", entry.getKey());
            kind.setAttribute("courses", String.valueOf((int) entry.getValue()[0]));
            kind.setAttribute("ects", fmt(entry.getValue()[1]));
            stats.appendChild(kind);
        }
        root.appendChild(stats);

        stripWhitespace(doc);

        Transformer transformer = TransformerFactory.newInstance().newTransformer();
        transformer.setOutputProperty(OutputKeys.INDENT, "yes");
        transformer.setOutputProperty(OutputKeys.ENCODING, "UTF-8");
        transformer.transform(new DOMSource(doc), new StreamResult(new File(args[1])));
        System.out.println("Wrote " + args[1]);
    }

    private static NodeList children(Element parent, String name) {
        // Only direct children, so e.g. a course does not see its lecturers' children.
        java.util.ArrayList<Node> list = new java.util.ArrayList<>();
        NodeList all = parent.getChildNodes();
        for (int i = 0; i < all.getLength(); i++) {
            Node child = all.item(i);
            if (child.getNodeType() == Node.ELEMENT_NODE && name.equals(child.getNodeName())) {
                list.add(child);
            }
        }
        return new NodeList() {
            public Node item(int index) { return list.get(index); }
            public int getLength() { return list.size(); }
        };
    }

    private static Iterable<Element> elements(NodeList nodes) {
        java.util.ArrayList<Element> list = new java.util.ArrayList<>();
        for (int i = 0; i < nodes.getLength(); i++) {
            list.add((Element) nodes.item(i));
        }
        return list;
    }

    private static String text(Element parent, String name) {
        NodeList list = children(parent, name);
        return list.getLength() == 0 ? "" : list.item(0).getTextContent().trim();
    }

    private static double number(String s) {
        return s.isBlank() ? 0 : Double.parseDouble(s);
    }

    private static String fmt(double value) {
        return String.format(Locale.ROOT, "%.2f", value);
    }

    /** Removes formatting whitespace so the serializer can indent cleanly. */
    private static void stripWhitespace(Node node) {
        NodeList children = node.getChildNodes();
        for (int i = children.getLength() - 1; i >= 0; i--) {
            Node child = children.item(i);
            if (child.getNodeType() == Node.TEXT_NODE && child.getTextContent().isBlank()) {
                node.removeChild(child);
            } else {
                stripWhitespace(child);
            }
        }
    }
}
