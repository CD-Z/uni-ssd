// Scenario: TU Wien courses and curricula (student ID ending in 6)
// Creates a small property graph: 16 nodes, 16 relationships.

// Courses
CREATE (c1:Course {number: '192.134', title: 'Grundzüge digitaler Systeme', ects: 6.0, kind: 'VU', language: 'de'})
CREATE (c2:Course {number: '186.813', title: 'Algorithmen und Datenstrukturen', ects: 6.0, kind: 'VU', language: 'de'})
CREATE (c3:Course {number: '192.041', title: 'Semistrukturierte Daten', ects: 6.0, kind: 'VU', language: 'de'})
CREATE (c4:Course {number: '192.052', title: 'Datenbanksysteme', ects: 4.5, kind: 'VU', language: 'en'})
CREATE (c5:Course {number: '192.067', title: 'Web Engineering', ects: 3.0, kind: 'UE', language: 'de'})

// Lecturers
CREATE (l1:Lecturer {id: 'l1', name: 'Anna Berger', email: 'anna.berger@tuwien.ac.at'})
CREATE (l2:Lecturer {id: 'l2', name: 'Thomas Reiter', email: 'thomas.reiter@tuwien.ac.at'})
CREATE (l3:Lecturer {id: 'l3', name: 'Sophie Novak', email: 'sophie.novak@tuwien.ac.at'})
CREATE (l4:Lecturer {id: 'l4', name: 'Miriam Steiner', email: 'miriam.steiner@tuwien.ac.at'})

// Curricula
CREATE (cu1:Curriculum {studyCode: 'UE 033 521', title: 'Informatik', degree: 'bachelor', totalEcts: 180})
CREATE (cu2:Curriculum {studyCode: 'UE 033 534', title: 'Wirtschaftsinformatik', degree: 'bachelor', totalEcts: 180})

// Assessments
CREATE (a1:Assessment {type: 'written', weight: 0.4})
CREATE (a2:Assessment {type: 'written', weight: 0.5})
CREATE (a3:Assessment {type: 'project', weight: 0.6})
CREATE (a4:Assessment {type: 'written', weight: 0.7})
CREATE (a5:Assessment {type: 'project', weight: 1.0})

// Teaching
CREATE (l1)-[:TEACHES]->(c1)
CREATE (l2)-[:TEACHES]->(c2)
CREATE (l3)-[:TEACHES]->(c3)
CREATE (l4)-[:TEACHES]->(c4)
CREATE (l3)-[:TEACHES]->(c5)

// Curriculum requirements (module info as relationship properties)
CREATE (cu1)-[:REQUIRES {category: 'compulsory', moduleEcts: 6.0}]->(c1)
CREATE (cu1)-[:REQUIRES {category: 'compulsory', moduleEcts: 6.0}]->(c2)
CREATE (cu1)-[:REQUIRES {category: 'elective', moduleEcts: 4.5}]->(c4)
CREATE (cu2)-[:REQUIRES {category: 'compulsory', moduleEcts: 6.0}]->(c3)
CREATE (cu2)-[:REQUIRES {category: 'compulsory', moduleEcts: 4.5}]->(c4)
CREATE (cu2)-[:REQUIRES {category: 'elective', moduleEcts: 3.0}]->(c5)

// Assessments
CREATE (c1)-[:HAS_ASSESSMENT]->(a1)
CREATE (c2)-[:HAS_ASSESSMENT]->(a2)
CREATE (c3)-[:HAS_ASSESSMENT]->(a3)
CREATE (c4)-[:HAS_ASSESSMENT]->(a4)
CREATE (c5)-[:HAS_ASSESSMENT]->(a5);
