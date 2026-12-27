// Runs the web app's algorithms outside the browser: node tests/webapp.test.js
const fs = require('fs')
const path = require('path')
const vm = require('vm')

const read = f => fs.readFileSync(path.join(__dirname, '..', 'webapp', f), 'utf8')
const ctx = vm.createContext({})
vm.runInContext(read('data.js') + '\n' + read('algorithms.js') + '\nthis.app = { NODES, ALGO_RUNNERS }', ctx)
const { NODES, ALGO_RUNNERS } = ctx.app

const settled = r => r.steps.filter(s => s.type === 'settle').length
let pairs = 0
let saved = 0
const failures = []

for (const a of NODES) {
  for (const b of NODES) {
    if (a.id === b.id) continue
    const truth = ALGO_RUNNERS.dijkstraHeap(a.id, b.id)
    for (const [id, run] of Object.entries(ALGO_RUNNERS)) {
      const got = run(a.id, b.id).totalDist
      if (Math.abs(got - truth.totalDist) > 1e-9) failures.push(`${id} ${a.id}->${b.id}: ${got} != ${truth.totalDist}`)
    }
    pairs++
    saved += 1 - settled(ALGO_RUNNERS.astar(a.id, b.id)) / settled(truth)
  }
}

if (failures.length) {
  console.error(failures.join('\n'))
  process.exit(1)
}
console.log(`All 5 algorithms agree on ${pairs} source-target pairs`)
console.log(`A* settles ${(100 * saved / pairs).toFixed(0)}% fewer nodes than Dijkstra on average`)
