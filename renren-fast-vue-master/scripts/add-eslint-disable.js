const fs = require('fs')
const path = require('path')

function walk (dir, files = []) {
  for (const name of fs.readdirSync(dir)) {
    const p = path.join(dir, name)
    if (fs.statSync(p).isDirectory()) {
      walk(p, files)
    } else if (name.endsWith('.vue')) {
      files.push(p)
    }
  }
  return files
}

const root = path.join(__dirname, '..', 'src')
let updated = 0
let already = 0
let noScript = 0

for (const file of walk(root)) {
  let content = fs.readFileSync(file, 'utf8')
  if (!/<script[\s>]/i.test(content)) {
    noScript++
    continue
  }
  if (/\/\* eslint-disable \*\//.test(content)) {
    already++
    continue
  }
  content = content.replace(/\/\* eslint-disable[^*]*\*\/\s*\r?\n/g, '')
  const newContent = content.replace(/(<script[^>]*>\r?\n?)/i, '$1/* eslint-disable */\n')
  if (newContent === content) {
    continue
  }
  fs.writeFileSync(file, newContent, 'utf8')
  updated++
  console.log(path.relative(path.join(__dirname, '..'), file))
}

console.log('Updated:', updated)
console.log('Already had eslint-disable:', already)
console.log('No script block:', noScript)
