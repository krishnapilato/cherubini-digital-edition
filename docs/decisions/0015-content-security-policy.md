# 0015. Content Security Policy on the web edition

**Status:** Accepted

## The question

The site has no accounts and no content written by users, so there is little to attack. But what if a component we depend on were compromised one day?

## The choice

- Tell the browser to accept only what comes from the site itself: no outside scripts, no data sent elsewhere. The policy is written into the published pages, because GitHub Pages can't send it as a header.
- Approve the one inline script by its fingerprint, calculated at every build.
- Leave the policy out of the development server and of the desktop's copy of the guide, where it would get in the way.
- Don't tell other sites which page a visitor comes from.

## What it means

- If a change breaks the policy, the interface tests fail.
- Other sites can still embed the page: this kind of policy can't prevent it.
- Anything new from outside has to be allowed first.
