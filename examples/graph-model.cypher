// 人工构造的示例数据，仅用于说明图谱结构。
CREATE (g:Graph {name: 'Demo Graph', status: 'ACTIVE'})
CREATE (a:GraphNode {name: '设备A', category: 'equipment'})
CREATE (b:GraphNode {name: '节点B', category: 'knowledge'})
CREATE (r:RelationType {name: '关联', code: 'RELATED_TO'})
CREATE (a)-[:BELONGS_TO]->(g)
CREATE (b)-[:BELONGS_TO]->(g)
CREATE (rel:GraphRelationship {label: '关联'})
CREATE (rel)-[:FROM_NODE]->(a)
CREATE (rel)-[:TO_NODE]->(b)
CREATE (rel)-[:HAS_TYPE]->(r);
