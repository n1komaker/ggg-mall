/**
 * 轻量 PubSub，兼容 pubsub-js 用法
 */
const topics = {}
let subUid = -1

export default {
  subscribe (topic, func) {
    if (!topics[topic]) {
      topics[topic] = {}
    }
    const token = String(++subUid)
    topics[topic][token] = func
    return token
  },
  publish (topic, args) {
    if (!topics[topic]) {
      return false
    }
    const subs = topics[topic]
    for (const key in subs) {
      if (Object.prototype.hasOwnProperty.call(subs, key)) {
        subs[key](topic, args)
      }
    }
    return true
  },
  unsubscribe (token) {
    if (!token) {
      return false
    }
    for (const topic in topics) {
      if (topics[topic][token]) {
        delete topics[topic][token]
        return token
      }
    }
    return false
  }
}
