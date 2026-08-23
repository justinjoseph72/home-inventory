
## find with limit categroy by descriptions
db.runCommand({
    find: "item_category",
    filter: {
        description: { $eq: "something" }
    },
    limit: 3
})

### find with limit category matching name with projection
db.runCommand({
    find: "item_category",
    filter: {
        name: { $regex: "^snack" }
    },
    projection: {_id: 1, name: 1},
    limit: 3
})

### find costco items in a room and show quantity and name and sort by date(descending) and quantity(ascending)
#### Note this does not flatten the response we need aggregation pipeline to flatten
db.runCommand({
    find : "costco_list",
    filter: {
        "location.room": { $eq : 'kitchen'}
    },
    projection: { 
        _id: 1,
        "item.itemName": 1,
        stock : 1,
        createdAt: 1
    },
    sort: {
        createdAt: -1,
        "stock.quantity": 1
    },
    comment: 'this is a test comment'
})

### Fetch using aggreation
db.runCommand(
{
 aggregate: "costco_list",
pipeline: [
{
$match: {
"location.name": { $eq : "kitchen"}
       }
},
{
$project: {
_id: 1,
name: "$item.itemName",
quantity: "$stock.quantity",
unit: "$stock.unit",
createdAt: 1
}
},
{ $sort: { createdAt: -1, "stock.quantity": 1 } }
],
cursor: {}
}
)


db.runCommand(
{
aggregate: "costco_list",
pipeline: [
{
$match: {
"location.name": { $eq : "kitchen"}
}
}
],
cursor: {}
}
)