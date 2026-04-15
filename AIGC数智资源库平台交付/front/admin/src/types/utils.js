export const convertToObject = (options) => Object.fromEntries(options.map(e => [e.value, e]))
